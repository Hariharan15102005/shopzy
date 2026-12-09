package com.shopzy.catalog.controller;

import com.shopzy.catalog.dto.ProductDetailDto;
import com.shopzy.catalog.dto.ProductFilterRequest;
import com.shopzy.catalog.dto.ProductSuggestionDto;
import com.shopzy.catalog.dto.ProductSummaryDto;
import com.shopzy.catalog.service.ProductService;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.common.dto.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Search, filter, sort, paginate, and inspect products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "List, search, filter, sort, and paginate products")
    public ApiResponse<PagedResponse<ProductSummaryDto>> listProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) Integer minDiscount,
            @RequestParam(required = false) Boolean deal,
            @RequestParam(required = false) Boolean bestSeller,
            @RequestParam(required = false) Boolean trending,
            @RequestParam(required = false) Boolean newArrival,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false, defaultValue = "featured") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        ProductFilterRequest filter = new ProductFilterRequest(
                q, category, brand, minPrice, maxPrice, minRating, inStock, minDiscount,
                deal, bestSeller, trending, newArrival, featured, sort
        );
        return ApiResponse.ok("Products retrieved", productService.searchProducts(filter, page, size));
    }

    @GetMapping("/{id:\\d+}")
    @Operation(summary = "Get product details by numeric ID")
    public ApiResponse<ProductDetailDto> getProductById(@PathVariable Long id) {
        return ApiResponse.ok("Product retrieved", productService.getProductById(id));
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get product details by SEO slug")
    public ApiResponse<ProductDetailDto> getProductBySlug(@PathVariable String slug) {
        return ApiResponse.ok("Product retrieved", productService.getProductBySlug(slug));
    }

    @GetMapping("/{id:\\d+}/related")
    @Operation(summary = "Get related products in the same category")
    public ApiResponse<List<ProductSummaryDto>> getRelatedProducts(
            @PathVariable Long id,
            @RequestParam(defaultValue = "4") int limit
    ) {
        return ApiResponse.ok("Related products retrieved", productService.getRelatedProducts(id, limit));
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Get autocomplete search suggestions from the catalogue")
    public ApiResponse<List<ProductSuggestionDto>> getSuggestions(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false) String category
    ) {
        return ApiResponse.ok("Suggestions retrieved", productService.getSuggestions(q, category));
    }
}
