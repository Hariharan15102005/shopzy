package com.shopzy.payment.gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Payment gateway configuration controlling sandbox simulation availability
 * and future Razorpay integration readiness.
 */
@ConfigurationProperties(prefix = "app.payment")
public record PaymentProperties(
        boolean simulatedEnabled,
        boolean razorpayEnabled,
        String razorpayKeyId
) {
}
