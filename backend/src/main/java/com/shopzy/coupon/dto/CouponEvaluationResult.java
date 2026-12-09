package com.shopzy.coupon.dto;

import com.shopzy.coupon.entity.Coupon;
import java.math.BigDecimal;

public record CouponEvaluationResult(
        Coupon coupon,
        String code,
        String title,
        BigDecimal eligibleSubtotal,
        BigDecimal discountAmount
) {
}
