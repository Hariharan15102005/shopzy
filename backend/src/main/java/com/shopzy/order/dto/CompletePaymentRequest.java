package com.shopzy.order.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CompletePaymentRequest(
        @Pattern(regexp = "^(SUCCESS|FAILURE)$", message = "Simulation outcome must be SUCCESS or FAILURE")
        String simulateOutcome,

        @Size(max = 60)
        String sandboxVpa,

        @Pattern(regexp = "^[0-9]{4}$", message = "Only last 4 digits label is permitted")
        String cardLast4Label
) {
}
