package com.shopzy.admin.bootstrap;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Controlled one-time initial administrator bootstrap configuration.
 * Disabled by default; requires explicit SHOPZY_ADMIN_BOOTSTRAP_ENABLED=true,
 * SHOPZY_ADMIN_EMAIL, and SHOPZY_ADMIN_PASSWORD.
 */
@ConfigurationProperties(prefix = "app.admin.bootstrap")
public record AdminBootstrapProperties(
        boolean enabled,
        String email,
        String password,
        String fullName,
        String phone
) {
}
