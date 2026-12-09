package com.shopzy.order.dto;

import com.shopzy.order.entity.DeliveryOption;
import java.math.BigDecimal;
import java.util.List;

public record CheckoutSummaryRequest(
        Long addressId,
        DeliveryOption deliveryOption,
        String couponCode
) {
}
