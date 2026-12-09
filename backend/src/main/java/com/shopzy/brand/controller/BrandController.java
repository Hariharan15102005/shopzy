package com.shopzy.brand.controller;

import com.shopzy.brand.dto.BrandDto;
import com.shopzy.brand.service.BrandService;
import com.shopzy.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/brands")
@Tag(name = "Brands", description = "List active brands and product counts")
public class BrandController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping
    @Operation(summary = "List active brands, optionally filtered by category slug")
    public ApiResponse<List<BrandDto>> getBrands(
            @RequestParam(required = false) String category
    ) {
        return ApiResponse.ok("Brands retrieved", brandService.getBrands(category));
    }
}
