package com.shopzy.catalog.dto;

import java.math.BigDecimal;

public record ProductSuggestionDto(
        Long id,
        String name,
        String slug,
        String brandName,
        String categoryName,
        BigDecimal price,
        String primaryImageUrl
) {
}
