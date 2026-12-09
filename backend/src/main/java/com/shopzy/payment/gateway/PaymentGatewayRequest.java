package com.shopzy.payment.gateway;

import com.shopzy.payment.entity.PaymentMethod;
import java.math.BigDecimal;

public record PaymentGatewayRequest(
        String orderReference,
        BigDecimal amount,
        PaymentMethod method,
        String simulateOutcome,
        String sandboxVpa,
        String cardLast4Label
) {
}
