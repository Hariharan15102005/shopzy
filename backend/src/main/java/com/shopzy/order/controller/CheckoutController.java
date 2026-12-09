package com.shopzy.order.controller;

import com.shopzy.common.dto.ApiResponse;
import com.shopzy.order.dto.CheckoutSummaryDto;
import com.shopzy.order.dto.CheckoutSummaryRequest;
import com.shopzy.order.dto.OrderDetailDto;
import com.shopzy.order.dto.PlaceOrderRequest;
import com.shopzy.order.service.CheckoutService;
import com.shopzy.order.service.CheckoutService.PlaceOrderOutcome;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/checkout")
@Tag(name = "Checkout", description = "Server-calculated checkout summary, delivery options, tax, and transactional order placement")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping("/summary")
    @PreAuthorize("hasAuthority('ORDER_CREATE')")
    @Operation(summary = "Compute server-side checkout summary with shipping, tax, coupon, and stock validation")
    public ApiResponse<CheckoutSummaryDto> getSummary(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @RequestBody(required = false) CheckoutSummaryRequest request
    ) {
        return ApiResponse.ok(
                "Checkout summary calculated",
                checkoutService.calculateSummary(principal.getUserId(), request)
        );
    }

    @PostMapping("/orders")
    @PreAuthorize("hasAuthority('ORDER_CREATE')")
    @Operation(summary = "Place a transactional order with idempotency protection, stock reservation, and payment simulation")
    public ResponseEntity<ApiResponse<OrderDetailDto>> placeOrder(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @Valid @RequestBody PlaceOrderRequest request
    ) {
        PlaceOrderOutcome outcome = checkoutService.placeOrder(principal.getUserId(), request);
        HttpStatus status = outcome.idempotentReplay() ? HttpStatus.OK : HttpStatus.CREATED;
        String message = outcome.idempotentReplay()
                ? "Duplicate order prevented; returning existing order"
                : "Order placed successfully";
        return ResponseEntity.status(status).body(ApiResponse.ok(message, outcome.order()));
    }
}
