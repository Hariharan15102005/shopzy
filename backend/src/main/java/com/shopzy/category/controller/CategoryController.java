package com.shopzy.category.controller;

import com.shopzy.category.dto.CategoryDto;
import com.shopzy.category.service.CategoryService;
import com.shopzy.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Categories", description = "Browse product categories and subcategories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(summary = "List main categories with subcategories and product counts")
    public ApiResponse<List<CategoryDto>> getCategories() {
        return ApiResponse.ok("Categories retrieved", categoryService.getAllMainCategories());
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get category details by slug")
    public ApiResponse<CategoryDto> getCategoryBySlug(@PathVariable String slug) {
        return ApiResponse.ok("Category retrieved", categoryService.getCategoryBySlug(slug));
    }
}
