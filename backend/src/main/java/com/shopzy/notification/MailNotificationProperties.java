package com.shopzy.notification;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Mail & password-reset security configuration backed by environment variables.
 */
@ConfigurationProperties(prefix = "app.mail")
public record MailNotificationProperties(
        String from,
        String host,
        long resetCooldownSeconds,
        int resetMaxAttempts
) {
}
