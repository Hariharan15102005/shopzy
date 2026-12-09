package com.shopzy.category.dto;

import java.util.List;

public record CategoryDto(
        Long id,
        String name,
        String slug,
        String description,
        String imageUrl,
        String iconName,
        long productCount,
        List<SubCategoryDto> subcategories
) {
}
