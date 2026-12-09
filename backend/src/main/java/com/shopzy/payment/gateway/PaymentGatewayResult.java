package com.shopzy.payment.gateway;

import com.shopzy.payment.entity.PaymentStatus;

public record PaymentGatewayResult(
        boolean success,
        PaymentStatus status,
        String providerCode,
        boolean gatewayConfigured,
        String transactionReference,
        String maskedInstrument,
        String failureReason
) {
}
