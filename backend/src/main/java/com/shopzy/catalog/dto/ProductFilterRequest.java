package com.shopzy.catalog.dto;

import java.math.BigDecimal;

public record ProductFilterRequest(
        String query,
        String categorySlug,
        String brandSlugOrName,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal minRating,
        Boolean inStock,
        Integer minDiscount,
        Boolean deal,
        Boolean bestSeller,
        Boolean trending,
        Boolean newArrival,
        Boolean featured,
        String sort
) {
}
