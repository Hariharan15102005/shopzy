package com.shopzy.order.dto;

import java.math.BigDecimal;

public record DeliveryOptionDto(
        String code,
        String label,
        int estimatedDays,
        BigDecimal fee,
        String estimatedArrivalDate
) {
}
