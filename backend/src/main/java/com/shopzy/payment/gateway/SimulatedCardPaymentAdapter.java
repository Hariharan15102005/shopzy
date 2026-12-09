package com.shopzy.payment.gateway;

import com.shopzy.payment.entity.PaymentMethod;
import com.shopzy.payment.entity.PaymentStatus;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Safe sandbox card simulation adapter. Never accepts or stores card numbers or CVV.
 * Disabled in production profile.
 */
@Component
@Profile("!prod")
public class SimulatedCardPaymentAdapter implements PaymentGatewayAdapter {

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.CARD_SIMULATED;
    }

    @Override
    public PaymentGatewayResult process(PaymentGatewayRequest request) {
        String outcome = request.simulateOutcome() != null ? request.simulateOutcome().trim().toUpperCase() : "SUCCESS";
        String txRef = "CARD-SIM-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        String last4 = (request.cardLast4Label() != null && request.cardLast4Label().matches("^[0-9]{4}$"))
                ? request.cardLast4Label()
                : "4242";
        String masked = "Sandbox Card •••• " + last4;

        return switch (outcome) {
            case "FAILURE" -> new PaymentGatewayResult(
                    false,
                    PaymentStatus.FAILED,
                    "SHOPZY_SANDBOX_CARD",
                    false,
                    txRef,
                    masked,
                    "Simulated card authorization declined by sandbox issuer"
            );
            case "PENDING" -> new PaymentGatewayResult(
                    true,
                    PaymentStatus.PENDING,
                    "SHOPZY_SANDBOX_CARD",
                    false,
                    txRef,
                    masked,
                    null
            );
            default -> new PaymentGatewayResult(
                    true,
                    PaymentStatus.PAID,
                    "SHOPZY_SANDBOX_CARD",
                    false,
                    txRef,
                    masked,
                    null
            );
        };
    }
}
