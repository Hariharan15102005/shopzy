package com.shopzy.order.dto;

import com.shopzy.order.entity.DeliveryOption;
import com.shopzy.payment.entity.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PlaceOrderRequest(
        @NotNull(message = "Delivery address is required")
        Long addressId,

        @NotNull(message = "Delivery option is required")
        DeliveryOption deliveryOption,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @NotBlank(message = "Idempotency key is required")
        @Size(max = 80)
        String idempotencyKey,

        @Size(max = 40)
        String couponCode,

        @Pattern(regexp = "^(SUCCESS|PENDING|FAILURE)$", message = "Simulation outcome must be SUCCESS, PENDING, or FAILURE")
        String simulateOutcome,

        @Size(max = 60)
        String sandboxVpa,

        @Pattern(regexp = "^[0-9]{4}$", message = "Only last 4 digits label is permitted")
        String cardLast4Label
) {
}
