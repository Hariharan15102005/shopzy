package com.shopzy.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartDto(
        Long id,
        List<CartItemDto> items,
        int totalItemsCount,
        BigDecimal mrpTotal,
        BigDecimal productSavings,
        BigDecimal subtotal,
        String appliedCouponCode,
        String appliedCouponTitle,
        BigDecimal couponDiscount,
        String couponNotice,
        BigDecimal shippingEstimate,
        BigDecimal freeShippingThreshold,
        BigDecimal grandTotal
) {
}
