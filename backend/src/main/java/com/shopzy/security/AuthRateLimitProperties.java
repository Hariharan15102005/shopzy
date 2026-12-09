package com.shopzy.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configurable application-level rate limiting for sensitive authentication endpoints.
 *
 * <p>Note: Uses bounded in-memory fixed-window counters per JVM instance.
 * When scaling horizontally to multiple backend instances, back this with a shared
 * distributed store (e.g., Redis) in addition to Nginx edge rate limiting.
 */
@ConfigurationProperties(prefix = "app.rate-limit")
public record AuthRateLimitProperties(
        boolean enabled,
        long windowSeconds,
        int maxTrackedKeys,
        int loginMaxRequests,
        int registerMaxRequests,
        int forgotPasswordMaxRequests,
        int resetPasswordMaxRequests,
        int refreshMaxRequests,
        String trustedProxies
) {
}
