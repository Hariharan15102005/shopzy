package com.shopzy.order.dto;

import java.math.BigDecimal;

public record OrderItemDto(
        Long id,
        Long productId,
        String sku,
        String productName,
        String productSlug,
        String brandName,
        String variantLabel,
        String primaryImageUrl,
        BigDecimal unitPrice,
        BigDecimal originalUnitPrice,
        int quantity,
        BigDecimal lineTotal
) {
}
