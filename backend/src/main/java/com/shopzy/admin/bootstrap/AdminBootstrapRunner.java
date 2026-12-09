package com.shopzy.admin.bootstrap;

import com.shopzy.admin.service.AuditLogService;
import com.shopzy.auth.entity.Role;
import com.shopzy.auth.repository.RoleRepository;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provisions a single initial ROLE_ADMIN account when explicitly enabled via environment variables.
 * Never creates default credentials, never duplicates an existing admin, and records an audit log entry.
 */
@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);
    private static final int MIN_ADMIN_PASSWORD_LENGTH = 12;

    private final AdminBootstrapProperties properties;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public AdminBootstrapRunner(
            AdminBootstrapProperties properties,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuditLogService auditLogService
    ) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        provisionIfConfigured();
    }

    @Transactional
    public boolean provisionIfConfigured() {
        if (!properties.enabled()) {
            return false;
        }

        String rawEmail = properties.email() != null ? properties.email().trim().toLowerCase() : "";
        String rawPassword = properties.password() != null ? properties.password() : "";
        if (rawEmail.isEmpty() || !rawEmail.contains("@") || rawEmail.length() > 180 || rawPassword.isBlank()) {
            log.warn("Admin bootstrap is enabled, but SHOPZY_ADMIN_EMAIL or SHOPZY_ADMIN_PASSWORD is missing or invalid; skipping.");
            return false;
        }
        if (rawPassword.length() < MIN_ADMIN_PASSWORD_LENGTH || rawPassword.contains("replace_with_")) {
            log.warn("Admin bootstrap rejected: SHOPZY_ADMIN_PASSWORD must be at least {} non-placeholder characters.",
                    MIN_ADMIN_PASSWORD_LENGTH);
            return false;
        }

        if (userRepository.countUsersByRoleName("ROLE_ADMIN") > 0) {
            log.info("Admin bootstrap skipped: an administrator account already exists.");
            return false;
        }

        if (userRepository.existsByEmailIgnoreCase(rawEmail)) {
            log.warn("Admin bootstrap skipped: an account with the configured bootstrap email already exists.");
            return false;
        }

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN missing from database"));

        User admin = new User();
        String name = (properties.fullName() != null && !properties.fullName().isBlank())
                ? properties.fullName().trim()
                : "Platform Administrator";
        String phone = (properties.phone() != null && !properties.phone().isBlank())
                ? properties.phone().trim()
                : "9000000000";

        admin.setFullName(name);
        admin.setEmail(rawEmail);
        admin.setPhone(phone);
        admin.setPasswordHash(passwordEncoder.encode(rawPassword));
        admin.setEnabled(true);
        admin.setEmailVerified(true);
        admin.setAccountLocked(false);
        admin.getRoles().add(adminRole);

        User saved = userRepository.save(admin);
        auditLogService.record(
                null,
                "ADMIN_BOOTSTRAPPED",
                "USER",
                String.valueOf(saved.getId()),
                "Initial administrator account provisioned via controlled environment bootstrap"
        );
        log.info("Initial ROLE_ADMIN account provisioned userId={}. Set SHOPZY_ADMIN_BOOTSTRAP_ENABLED=false after verification.",
                saved.getId());
        return true;
    }
}
