package com.shopzy.coupon.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record CouponDto(
        Long id,
        String code,
        String title,
        String description,
        String discountType,
        BigDecimal discountValue,
        BigDecimal minPurchaseAmount,
        BigDecimal maxDiscountAmount,
        Instant expiresAt,
        boolean firstOrderOnly,
        String restrictedCategorySlug,
        String restrictedCategoryName,
        boolean active
) {
}
