package com.shopzy.admin.controller;

import com.shopzy.admin.dto.AdminDtos.AdminBrandDto;
import com.shopzy.admin.dto.AdminDtos.AdminCategoryDto;
import com.shopzy.admin.dto.AdminDtos.AdminProductDto;
import com.shopzy.admin.dto.AdminRequests.BrandUpsertRequest;
import com.shopzy.admin.dto.AdminRequests.CategoryUpsertRequest;
import com.shopzy.admin.dto.AdminRequests.ProductUpsertRequest;
import com.shopzy.admin.service.AdminCatalogService;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Catalog", description = "Admin product, category, and brand CRUD")
public class AdminCatalogController {

    private final AdminCatalogService catalogService;

    public AdminCatalogController(AdminCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/products")
    @Operation(summary = "List products with admin search and active filter")
    public ApiResponse<PagedResponse<AdminProductDto>> listProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ApiResponse.ok("Products retrieved", catalogService.listProducts(q, activeOnly, page, size));
    }

    @PostMapping("/products")
    @Operation(summary = "Create a new product and synchronize initial inventory")
    public ResponseEntity<ApiResponse<AdminProductDto>> createProduct(
            @Valid @RequestBody ProductUpsertRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        AdminProductDto created = catalogService.createProduct(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product created successfully", created));
    }

    @PutMapping("/products/{id}")
    @Operation(summary = "Update product details and inventory stock")
    public ApiResponse<AdminProductDto> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpsertRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Product updated successfully", catalogService.updateProduct(id, request, principal));
    }

    @PatchMapping("/products/{id}/status")
    @Operation(summary = "Activate or deactivate a product")
    public ApiResponse<AdminProductDto> setProductStatus(
            @PathVariable Long id,
            @RequestParam boolean active,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Product status updated", catalogService.setProductActive(id, active, principal));
    }

    @DeleteMapping("/products/{id}")
    @Operation(summary = "Deactivate (soft-delete) a product")
    public ApiResponse<AdminProductDto> deleteProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Product deactivated", catalogService.setProductActive(id, false, principal));
    }

    @GetMapping("/categories")
    @Operation(summary = "List all categories for admin management")
    public ApiResponse<List<AdminCategoryDto>> listCategories() {
        return ApiResponse.ok("Categories retrieved", catalogService.listCategories());
    }

    @PostMapping("/categories")
    @Operation(summary = "Create a category or subcategory")
    public ResponseEntity<ApiResponse<AdminCategoryDto>> createCategory(
            @Valid @RequestBody CategoryUpsertRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Category created", catalogService.createCategory(request, principal)));
    }

    @PutMapping("/categories/{id}")
    @Operation(summary = "Update a category")
    public ApiResponse<AdminCategoryDto> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryUpsertRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Category updated", catalogService.updateCategory(id, request, principal));
    }

    @GetMapping("/brands")
    @Operation(summary = "List all brands for admin management")
    public ApiResponse<List<AdminBrandDto>> listBrands() {
        return ApiResponse.ok("Brands retrieved", catalogService.listBrands());
    }

    @PostMapping("/brands")
    @Operation(summary = "Create a brand")
    public ResponseEntity<ApiResponse<AdminBrandDto>> createBrand(
            @Valid @RequestBody BrandUpsertRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Brand created", catalogService.createBrand(request, principal)));
    }

    @PutMapping("/brands/{id}")
    @Operation(summary = "Update a brand")
    public ApiResponse<AdminBrandDto> updateBrand(
            @PathVariable Long id,
            @Valid @RequestBody BrandUpsertRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Brand updated", catalogService.updateBrand(id, request, principal));
    }
}
