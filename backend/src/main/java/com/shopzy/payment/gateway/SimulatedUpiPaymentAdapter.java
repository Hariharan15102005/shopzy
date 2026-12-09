package com.shopzy.payment.gateway;

import com.shopzy.payment.entity.PaymentMethod;
import com.shopzy.payment.entity.PaymentStatus;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
public class SimulatedUpiPaymentAdapter implements PaymentGatewayAdapter {

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.UPI_SIMULATED;
    }

    @Override
    public PaymentGatewayResult process(PaymentGatewayRequest request) {
        String outcome = request.simulateOutcome() != null ? request.simulateOutcome().trim().toUpperCase() : "SUCCESS";
        String txRef = "UPI-SIM-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        String maskedVpa = maskVpa(request.sandboxVpa());

        return switch (outcome) {
            case "FAILURE" -> new PaymentGatewayResult(
                    false,
                    PaymentStatus.FAILED,
                    "SHOPZY_SANDBOX_UPI",
                    false,
                    txRef,
                    maskedVpa,
                    "Simulated UPI collect request declined in sandbox mode"
            );
            case "PENDING" -> new PaymentGatewayResult(
                    true,
                    PaymentStatus.PENDING,
                    "SHOPZY_SANDBOX_UPI",
                    false,
                    txRef,
                    maskedVpa,
                    null
            );
            default -> new PaymentGatewayResult(
                    true,
                    PaymentStatus.PAID,
                    "SHOPZY_SANDBOX_UPI",
                    false,
                    txRef,
                    maskedVpa,
                    null
            );
        };
    }

    private String maskVpa(String rawVpa) {
        if (rawVpa == null || rawVpa.isBlank()) {
            return "Sandbox UPI (demo@upi)";
        }
        String trimmed = rawVpa.trim();
        int atIdx = trimmed.indexOf('@');
        if (atIdx <= 1) {
            return "UPI: ****";
        }
        String prefix = trimmed.substring(0, Math.min(2, atIdx));
        return "UPI: " + prefix + "***" + trimmed.substring(atIdx);
    }
}
