package com.shopzy.cart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplyCouponRequest(
        @NotBlank(message = "Coupon code is required")
        @Size(max = 40)
        String code
) {
}
