package com.shopzy.catalog.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ProductDetailDto(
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
        String shortDescription,
        String description,
        Map<String, String> specifications,
        BigDecimal price,
        BigDecimal originalPrice,
        int discountPercent,
        BigDecimal ratingAverage,
        int reviewCount,
        int stockQuantity,
        boolean inStock,
        String badgeLabel,
        String warrantyInfo,
        String returnPolicy,
        String primaryImageUrl,
        List<ProductImageDto> images,
        List<ProductVariantDto> variants
) {
}
