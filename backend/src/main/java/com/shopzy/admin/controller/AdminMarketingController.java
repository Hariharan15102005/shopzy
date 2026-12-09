package com.shopzy.admin.controller;

import com.shopzy.admin.dto.AdminDtos.PromotionDto;
import com.shopzy.admin.dto.AdminRequests.PromotionUpsertRequest;
import com.shopzy.admin.service.AdminManagementService;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/promotions")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Promotions", description = "Campaign and promotional banner management")
public class AdminMarketingController {

    private final AdminManagementService managementService;

    public AdminMarketingController(AdminManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping
    @Operation(summary = "List all storefront promotions")
    public ApiResponse<List<PromotionDto>> listPromotions() {
        return ApiResponse.ok("Promotions retrieved", managementService.listPromotions());
    }

    @PostMapping
    @Operation(summary = "Create a promotion campaign")
    public ResponseEntity<ApiResponse<PromotionDto>> createPromotion(
            @Valid @RequestBody PromotionUpsertRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Promotion created", managementService.createPromotion(request, principal)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a promotion campaign")
    public ApiResponse<PromotionDto> updatePromotion(
            @PathVariable Long id,
            @Valid @RequestBody PromotionUpsertRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Promotion updated", managementService.updatePromotion(id, request, principal));
    }

    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle active state of a promotion campaign")
    public ApiResponse<PromotionDto> togglePromotion(
            @PathVariable Long id,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Promotion status toggled", managementService.togglePromotion(id, principal));
    }
}
