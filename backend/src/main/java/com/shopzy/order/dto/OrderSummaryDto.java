package com.shopzy.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record OrderSummaryDto(
        Long id,
        String orderReference,
        String status,
        int totalItemsCount,
        BigDecimal grandTotal,
        String paymentMethod,
        String paymentStatus,
        String deliveryOption,
        LocalDate estimatedDeliveryDate,
        Instant createdAt,
        List<OrderItemDto> items
) {
}
