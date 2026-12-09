package com.shopzy.catalog.dto;

import java.math.BigDecimal;

public record ProductSummaryDto(
        Long id,
        String sku,
        String name,
        String slug,
        String brandName,
        String brandSlug,
        String categoryName,
        String categorySlug,
        String parentCategoryName,
        String parentCategorySlug,
        BigDecimal price,
        BigDecimal originalPrice,
        int discountPercent,
        BigDecimal ratingAverage,
        int reviewCount,
        int stockQuantity,
        boolean inStock,
        String badgeLabel,
        String primaryImageUrl,
        boolean dealOfDay,
        boolean trending,
        boolean newArrival
) {
}
