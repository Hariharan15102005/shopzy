package com.shopzy.coupon.dto;

import com.shopzy.coupon.entity.DiscountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public record CreateCouponRequest(
        @NotBlank(message = "Coupon code is required")
        @Size(min = 3, max = 40)
        String code,

        @NotBlank(message = "Title is required")
        @Size(max = 140)
        String title,

        @Size(max = 500)
        String description,

        @NotNull(message = "Discount type is required")
        DiscountType discountType,

        @NotNull(message = "Discount value is required")
        @DecimalMin(value = "0.01", message = "Discount value must be positive")
        BigDecimal discountValue,

        @DecimalMin(value = "0.00")
        BigDecimal minPurchaseAmount,

        @DecimalMin(value = "0.01")
        BigDecimal maxDiscountAmount,

        Instant startsAt,
        Instant expiresAt,

        @Min(1)
        Integer usageLimitTotal,

        @Min(1)
        Integer usageLimitPerUser,

        Boolean firstOrderOnly,
        String restrictedCategorySlug,
        Boolean active
) {
}
