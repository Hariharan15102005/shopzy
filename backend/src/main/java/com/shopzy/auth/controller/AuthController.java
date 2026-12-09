package com.shopzy.auth.controller;

import com.shopzy.auth.dto.AuthResponse;
import com.shopzy.auth.dto.ForgotPasswordRequest;
import com.shopzy.auth.dto.ForgotPasswordResponse;
import com.shopzy.auth.dto.LoginRequest;
import com.shopzy.auth.dto.RegisterRequest;
import com.shopzy.auth.dto.ResetPasswordRequest;
import com.shopzy.auth.service.AuthService;
import com.shopzy.auth.service.AuthService.AuthSessionResult;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.security.JwtProperties;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Customer registration, login, JWT refresh rotation, logout, and password reset")
public class AuthController {

    private final AuthService authService;
    private final JwtProperties jwtProperties;

    public AuthController(AuthService authService, JwtProperties jwtProperties) {
        this.authService = authService;
        this.jwtProperties = jwtProperties;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new customer account")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletResponse response
    ) {
        AuthSessionResult result = authService.register(request);
        attachRefreshCookie(response, result.rawRefreshToken(), jwtProperties.refreshExpirationMs());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Account registered successfully", result.response()));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate customer/admin and issue JWT access token + HttpOnly refresh cookie")
    public ApiResponse<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response
    ) {
        AuthSessionResult result = authService.login(request);
        attachRefreshCookie(response, result.rawRefreshToken(), jwtProperties.refreshExpirationMs());
        return ApiResponse.ok("Signed in successfully", result.response());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate HttpOnly refresh token and issue a fresh JWT access token")
    public ApiResponse<AuthResponse> refresh(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String rawToken = extractRefreshCookie(request);
        AuthSessionResult result = authService.refresh(rawToken);
        attachRefreshCookie(response, result.rawRefreshToken(), jwtProperties.refreshExpirationMs());
        return ApiResponse.ok("Session refreshed", result.response());
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke refresh session and clear HttpOnly refresh cookie")
    public ApiResponse<Void> logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String rawToken = extractRefreshCookie(request);
        authService.logout(rawToken);
        attachRefreshCookie(response, "", 0L);
        return ApiResponse.ok("Signed out successfully", null);
    }

    @PostMapping("/logout-all")
    @Operation(summary = "Revoke all active refresh sessions for the authenticated user")
    public ApiResponse<Void> logoutAll(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            HttpServletResponse response
    ) {
        authService.logoutAll(principal.getUserId());
        attachRefreshCookie(response, "", 0L);
        return ApiResponse.ok("Signed out from all devices", null);
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request a password reset verification code")
    public ApiResponse<ForgotPasswordResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        return ApiResponse.ok("Reset request processed", authService.forgotPassword(request));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using verification code")
    public ApiResponse<Void> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        authService.resetPassword(request);
        return ApiResponse.ok("Password updated successfully. Please sign in.", null);
    }

    private void attachRefreshCookie(HttpServletResponse response, String value, long maxAgeMs) {
        ResponseCookie cookie = ResponseCookie.from(jwtProperties.cookieName(), value)
                .httpOnly(true)
                .secure(jwtProperties.cookieSecure())
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(Duration.ofMillis(maxAgeMs))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String extractRefreshCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (jwtProperties.cookieName().equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
