package com.shopzy.cart.dto;

import java.math.BigDecimal;

public record CartItemDto(
        Long id,
        Long productId,
        String productSlug,
        String sku,
        String productName,
        String brandName,
        String categorySlug,
        String primaryImageUrl,
        Long variantId,
        String variantLabel,
        BigDecimal unitPrice,
        BigDecimal originalUnitPrice,
        BigDecimal lineTotal,
        int quantity,
        int availableStock,
        int maxAllowedQuantity,
        boolean inStock,
        boolean lowStock,
        String stockStatus
) {
}
