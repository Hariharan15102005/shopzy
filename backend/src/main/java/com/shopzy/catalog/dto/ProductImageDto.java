package com.shopzy.catalog.dto;

public record ProductImageDto(
        Long id,
        String imageUrl,
        String altText,
        int sortOrder,
        boolean primary
) {
}
