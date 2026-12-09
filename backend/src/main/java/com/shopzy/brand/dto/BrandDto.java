package com.shopzy.brand.dto;

public record BrandDto(
        Long id,
        String name,
        String slug,
        String tagline,
        String logoUrl,
        long productCount
) {
}
