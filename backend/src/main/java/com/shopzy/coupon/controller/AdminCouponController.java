package com.shopzy.coupon.controller;

import com.shopzy.admin.service.AuditLogService;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.coupon.dto.CouponDto;
import com.shopzy.coupon.dto.CreateCouponRequest;
import com.shopzy.coupon.service.CouponService;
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
@RequestMapping("/api/v1/admin/coupons")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Coupons", description = "Admin coupon creation, editing, and toggling")
public class AdminCouponController {

    private final CouponService couponService;
    private final AuditLogService auditLogService;

    public AdminCouponController(CouponService couponService, AuditLogService auditLogService) {
        this.couponService = couponService;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @Operation(summary = "List all coupons including expired and inactive ones")
    public ApiResponse<List<CouponDto>> listAll() {
        return ApiResponse.ok("All coupons retrieved", couponService.listAllCoupons());
    }

    @PostMapping
    @Operation(summary = "Create a new promotional coupon")
    public ResponseEntity<ApiResponse<CouponDto>> create(
            @Valid @RequestBody CreateCouponRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        CouponDto created = couponService.createCoupon(request);
        auditLogService.record(principal, "COUPON_CREATED", "COUPON", String.valueOf(created.id()),
                "code=" + created.code());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Coupon created successfully", created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing coupon")
    public ApiResponse<CouponDto> update(
            @PathVariable Long id,
            @Valid @RequestBody CreateCouponRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        CouponDto updated = couponService.updateCoupon(id, request);
        auditLogService.record(principal, "COUPON_UPDATED", "COUPON", String.valueOf(id),
                "code=" + updated.code());
        return ApiResponse.ok("Coupon updated successfully", updated);
    }

    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle active state of a coupon")
    public ApiResponse<CouponDto> toggle(
            @PathVariable Long id,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        CouponDto toggled = couponService.toggleCouponActive(id);
        auditLogService.record(principal, "COUPON_TOGGLED", "COUPON", String.valueOf(id),
                "active=" + toggled.active());
        return ApiResponse.ok("Coupon status toggled", toggled);
    }
}
