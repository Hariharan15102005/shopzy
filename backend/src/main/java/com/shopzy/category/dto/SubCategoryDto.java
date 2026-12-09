package com.shopzy.category.dto;

public record SubCategoryDto(
        Long id,
        String name,
        String slug,
        String description,
        long productCount
) {
}
