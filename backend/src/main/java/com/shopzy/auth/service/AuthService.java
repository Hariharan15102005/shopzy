package com.shopzy.auth.service;

import com.shopzy.auth.dto.AuthResponse;
import com.shopzy.auth.dto.ForgotPasswordRequest;
import com.shopzy.auth.dto.ForgotPasswordResponse;
import com.shopzy.auth.dto.LoginRequest;
import com.shopzy.auth.dto.RegisterRequest;
import com.shopzy.auth.dto.ResetPasswordRequest;
import com.shopzy.auth.entity.PasswordResetToken;
import com.shopzy.auth.entity.RefreshToken;
import com.shopzy.auth.entity.Role;
import com.shopzy.auth.repository.PasswordResetTokenRepository;
import com.shopzy.auth.repository.RefreshTokenRepository;
import com.shopzy.auth.repository.RoleRepository;
import com.shopzy.exception.ConflictException;
import com.shopzy.exception.UnauthorizedException;
import com.shopzy.notification.MailNotificationProperties;
import com.shopzy.notification.PasswordResetEmailService;
import com.shopzy.security.JwtProperties;
import com.shopzy.security.JwtService;
import com.shopzy.security.TokenHashUtil;
import com.shopzy.user.dto.UserProfileDto;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import com.shopzy.user.service.UserService;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final long RESET_CODE_EXPIRY_SECONDS = 900L;
    private static final String GENERIC_RESET_NOTICE =
            "If an account exists for this email, password reset instructions have been processed.";

    public record AuthSessionResult(AuthResponse response, String rawRefreshToken) {
    }

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final MailNotificationProperties mailProperties;
    private final PasswordResetEmailService passwordResetEmailService;
    private final Environment environment;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties,
            MailNotificationProperties mailProperties,
            PasswordResetEmailService passwordResetEmailService,
            Environment environment
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.mailProperties = mailProperties;
        this.passwordResetEmailService = passwordResetEmailService;
        this.environment = environment;
    }

    @Transactional
    public AuthSessionResult register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }

        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }

        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseThrow(() -> new IllegalStateException("Default ROLE_CUSTOMER missing from database"));

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(request.phone().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        user.setEmailVerified(false);
        user.setAccountLocked(false);
        user.setLastLoginAt(Instant.now());
        user.getRoles().add(customerRole);

        User saved = userRepository.save(user);
        log.info("Registered new customer account userId={}", saved.getId());
        return issueTokensForUser(saved);
    }

    @Transactional
    public AuthSessionResult login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!Boolean.TRUE.equals(user.getEnabled()) || Boolean.TRUE.equals(user.getAccountLocked())) {
            throw new UnauthorizedException("This account is disabled or locked");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        return issueTokensForUser(user);
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthSessionResult refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new UnauthorizedException("Missing refresh token");
        }

        String incomingHash = TokenHashUtil.sha256(rawRefreshToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(incomingHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh session"));

        if (Boolean.TRUE.equals(existing.getRevoked())) {
            // Reuse detection: revoke all active sessions for this account
            refreshTokenRepository.revokeAllActiveByUserId(existing.getUser().getId());
            log.warn("Refresh token reuse detected; revoked active sessions for userId={}", existing.getUser().getId());
            throw new UnauthorizedException("Refresh session was revoked; please sign in again");
        }

        if (existing.getExpiresAt().isBefore(Instant.now())) {
            existing.setRevoked(true);
            refreshTokenRepository.save(existing);
            throw new UnauthorizedException("Refresh session expired; please sign in again");
        }

        User user = existing.getUser();
        if (!Boolean.TRUE.equals(user.getEnabled()) || Boolean.TRUE.equals(user.getAccountLocked())) {
            throw new UnauthorizedException("Account is disabled or locked");
        }

        String nextRawToken = TokenHashUtil.generateOpaqueToken();
        String nextHash = TokenHashUtil.sha256(nextRawToken);

        existing.setRevoked(true);
        existing.setReplacedByTokenHash(nextHash);
        refreshTokenRepository.save(existing);

        RefreshToken nextToken = new RefreshToken();
        nextToken.setUser(user);
        nextToken.setTokenHash(nextHash);
        nextToken.setExpiresAt(Instant.now().plusMillis(jwtProperties.refreshExpirationMs()));
        nextToken.setRevoked(false);
        refreshTokenRepository.save(nextToken);

        AuthResponse authResponse = buildAuthResponse(user);
        return new AuthSessionResult(authResponse, nextRawToken);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        String hash = TokenHashUtil.sha256(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
    }

    @Transactional
    public void logoutAll(Long userId) {
        refreshTokenRepository.revokeAllActiveByUserId(userId);
        log.info("Revoked all active refresh sessions for userId={}", userId);
    }

    @Transactional
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        boolean isProd = environment.acceptsProfiles(Profiles.of("prod"));
        boolean isDevOrTest = !isProd && environment.acceptsProfiles(Profiles.of("dev", "test"));
        boolean emailProviderConfigured = passwordResetEmailService.isEmailProviderConfigured();
        String generatedCode = null;

        var userOpt = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            long cooldownSeconds = Math.max(0L, mailProperties.resetCooldownSeconds());
            var latestOpt = passwordResetTokenRepository.findTopByUserIdOrderByCreatedAtDesc(user.getId());
            boolean inCooldown = latestOpt.isPresent()
                    && cooldownSeconds > 0
                    && latestOpt.get().getCreatedAt() != null
                    && latestOpt.get().getCreatedAt().plusSeconds(cooldownSeconds).isAfter(Instant.now());

            if (inCooldown) {
                log.info("Password reset request throttled by resend cooldown for userId={}", user.getId());
            } else {
                passwordResetTokenRepository.invalidateAllActiveByUserId(user.getId());

                String rawCode = TokenHashUtil.generateNumericResetCode();
                int maxAttempts = Math.max(1, mailProperties.resetMaxAttempts());
                PasswordResetToken resetToken = new PasswordResetToken();
                resetToken.setUser(user);
                resetToken.setCodeHash(TokenHashUtil.sha256(rawCode));
                resetToken.setExpiresAt(Instant.now().plusSeconds(RESET_CODE_EXPIRY_SECONDS));
                resetToken.setUsed(false);
                resetToken.setFailedAttempts(0);
                resetToken.setMaxAttempts(maxAttempts);
                passwordResetTokenRepository.save(resetToken);

                boolean dispatched = passwordResetEmailService.sendPasswordResetCode(
                        user.getEmail(),
                        user.getFullName(),
                        rawCode,
                        RESET_CODE_EXPIRY_SECONDS / 60L
                );
                log.info("Password reset code generated for userId={} emailDispatched={}", user.getId(), dispatched);

                if (isDevOrTest && !dispatched) {
                    generatedCode = rawCode;
                }
            }
        }

        return new ForgotPasswordResponse(emailProviderConfigured, generatedCode, GENERIC_RESET_NOTICE);
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }

        String normalizedEmail = request.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid or expired reset code"));

        PasswordResetToken resetToken = passwordResetTokenRepository
                .findTopByUserIdAndUsedFalseOrderByCreatedAtDesc(user.getId())
                .orElseThrow(() -> new UnauthorizedException("Invalid or expired reset code"));

        if (resetToken.getExpiresAt().isBefore(Instant.now())) {
            resetToken.setUsed(true);
            passwordResetTokenRepository.save(resetToken);
            throw new UnauthorizedException("Reset code has expired; please request a new one");
        }

        int currentAttempts = resetToken.getFailedAttempts() != null ? resetToken.getFailedAttempts() : 0;
        int maxAttempts = resetToken.getMaxAttempts() != null && resetToken.getMaxAttempts() > 0
                ? resetToken.getMaxAttempts()
                : 5;
        if (currentAttempts >= maxAttempts) {
            resetToken.setUsed(true);
            passwordResetTokenRepository.save(resetToken);
            throw new UnauthorizedException("Reset code locked due to excessive failed attempts; please request a new one");
        }

        String incomingHash = TokenHashUtil.sha256(request.resetCode().trim());
        if (!incomingHash.equals(resetToken.getCodeHash())) {
            int nextAttempts = currentAttempts + 1;
            resetToken.setFailedAttempts(nextAttempts);
            if (nextAttempts >= maxAttempts) {
                resetToken.setUsed(true);
            }
            passwordResetTokenRepository.save(resetToken);
            throw new UnauthorizedException(nextAttempts >= maxAttempts
                    ? "Reset code locked due to excessive failed attempts; please request a new one"
                    : "Invalid or expired reset code");
        }

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        refreshTokenRepository.revokeAllActiveByUserId(user.getId());
    }

    private AuthSessionResult issueTokensForUser(User user) {
        String rawRefresh = TokenHashUtil.generateOpaqueToken();
        RefreshToken refreshEntity = new RefreshToken();
        refreshEntity.setUser(user);
        refreshEntity.setTokenHash(TokenHashUtil.sha256(rawRefresh));
        refreshEntity.setExpiresAt(Instant.now().plusMillis(jwtProperties.refreshExpirationMs()));
        refreshEntity.setRevoked(false);
        refreshTokenRepository.save(refreshEntity);

        return new AuthSessionResult(buildAuthResponse(user), rawRefresh);
    }

    private AuthResponse buildAuthResponse(User user) {
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .sorted()
                .toList();
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), roles);
        UserProfileDto profile = UserService.toProfileDto(user);
        return new AuthResponse(accessToken, "Bearer", jwtService.getAccessExpirationSeconds(), profile);
    }
}
