package com.shopzy.cart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UpdateCartQuantityRequest(
        @Min(value = 0, message = "Quantity cannot be negative")
        @Max(value = 10, message = "Maximum 10 units allowed per item")
        int quantity
) {
}
