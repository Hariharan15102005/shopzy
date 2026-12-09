package com.shopzy.cart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddCartItemRequest(
        @NotNull(message = "Product ID is required")
        Long productId,

        Long variantId,

        @Min(value = 1, message = "Quantity must be at least 1")
        @Max(value = 10, message = "Maximum 10 units allowed per item")
        int quantity
) {
}
