package com.shopzy.coupon.controller;

import com.shopzy.common.dto.ApiResponse;
import com.shopzy.coupon.dto.CouponDto;
import com.shopzy.coupon.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/coupons")
@Tag(name = "Coupons", description = "Available promotional coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping("/available")
    @Operation(summary = "List currently active, non-expired promotional coupons")
    public ApiResponse<List<CouponDto>> listAvailableCoupons() {
        return ApiResponse.ok("Available coupons retrieved", couponService.listAvailableCoupons());
    }
}
