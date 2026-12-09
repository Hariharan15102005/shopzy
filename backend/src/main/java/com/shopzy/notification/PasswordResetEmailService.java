package com.shopzy.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Transactional email delivery service using Spring Boot Mail.
 * Handles unconfigured environments and SMTP delivery failures safely without leaking secrets or codes.
 */
@Service
public class PasswordResetEmailService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetEmailService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final MailNotificationProperties mailProperties;

    public PasswordResetEmailService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            MailNotificationProperties mailProperties
    ) {
        this.mailSenderProvider = mailSenderProvider;
        this.mailProperties = mailProperties;
    }

    public boolean isEmailProviderConfigured() {
        return mailProperties.host() != null
                && !mailProperties.host().isBlank()
                && mailSenderProvider.getIfAvailable() != null;
    }

    /**
     * Attempts to send a password reset code email.
     *
     * @return true if dispatched via configured mail provider; false if unconfigured or delivery failed safely.
     */
    public boolean sendPasswordResetCode(String recipientEmail, String recipientName, String rawCode, long expiryMinutes) {
        if (!isEmailProviderConfigured()) {
            return false;
        }
        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender == null) {
            return false;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            String fromAddress = (mailProperties.from() != null && !mailProperties.from().isBlank())
                    ? mailProperties.from()
                    : "no-reply@shopzy.in";
            message.setFrom(fromAddress);
            message.setTo(recipientEmail);
            message.setSubject("SHOPZY Password Reset Verification Code");
            message.setText(
                    "Hello " + (recipientName != null && !recipientName.isBlank() ? recipientName : "Customer") + ",\n\n"
                            + "Use the following 6-digit verification code to reset your SHOPZY password:\n\n"
                            + rawCode + "\n\n"
                            + "This code expires in " + expiryMinutes + " minutes and can only be used once.\n"
                            + "If you did not request a password reset, you can safely ignore this message.\n\n"
                            + "— SHOPZY Security"
            );
            sender.send(message);
            return true;
        } catch (MailException ex) {
            log.warn("event=password_reset_email_failed reason={}", ex.getClass().getSimpleName());
            return false;
        }
    }
}
