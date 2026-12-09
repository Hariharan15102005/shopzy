package com.shopzy.catalog.dto;

import java.math.BigDecimal;

public record ProductVariantDto(
        Long id,
        String variantSku,
        String color,
        String size,
        BigDecimal priceOverride,
        int stockQuantity
) {
}
