package com.shopzy.wishlist.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record WishlistItemDto(
        Long id,
        Long productId,
        String productSlug,
        String sku,
        String name,
        String brandName,
        String categoryName,
        String primaryImageUrl,
        BigDecimal price,
        BigDecimal originalPrice,
        int discountPercent,
        int availableStock,
        boolean inStock,
        boolean lowStock,
        String stockStatus,
        Instant addedAt
) {
}
