package com.shopzy.cart.controller;

import com.shopzy.cart.dto.AddCartItemRequest;
import com.shopzy.cart.dto.ApplyCouponRequest;
import com.shopzy.cart.dto.CartDto;
import com.shopzy.cart.dto.UpdateCartQuantityRequest;
import com.shopzy.cart.service.CartService;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cart")
@Tag(name = "Shopping Cart", description = "Persistent shopping cart, backend price calculation, stock validation, and coupons")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @Operation(summary = "Get current customer's persistent shopping cart")
    public ApiResponse<CartDto> getCart(@AuthenticationPrincipal ShopzyUserDetails principal) {
        return ApiResponse.ok("Cart retrieved", cartService.getCart(principal.getUserId()));
    }

    @PostMapping("/items")
    @Operation(summary = "Add a product (and optional variant) to the shopping cart")
    public ApiResponse<CartDto> addItem(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        return ApiResponse.ok("Item added to cart", cartService.addItem(principal.getUserId(), request));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Update cart item quantity (0 removes the item)")
    public ApiResponse<CartDto> updateQuantity(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartQuantityRequest request
    ) {
        return ApiResponse.ok(
                "Cart updated",
                cartService.updateQuantity(principal.getUserId(), itemId, request.quantity())
        );
    }

    @PatchMapping("/items/{itemId}/increment")
    @Operation(summary = "Increase cart item quantity by 1")
    public ApiResponse<CartDto> incrementItem(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable Long itemId
    ) {
        return ApiResponse.ok("Quantity increased", cartService.incrementItem(principal.getUserId(), itemId));
    }

    @PatchMapping("/items/{itemId}/decrement")
    @Operation(summary = "Decrease cart item quantity by 1 (removes item when quantity reaches 0)")
    public ApiResponse<CartDto> decrementItem(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable Long itemId
    ) {
        return ApiResponse.ok("Quantity decreased", cartService.decrementItem(principal.getUserId(), itemId));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove an item from the shopping cart")
    public ApiResponse<CartDto> removeItem(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable Long itemId
    ) {
        return ApiResponse.ok("Item removed from cart", cartService.removeItem(principal.getUserId(), itemId));
    }

    @DeleteMapping
    @Operation(summary = "Clear all items and coupons from the shopping cart")
    public ApiResponse<CartDto> clearCart(@AuthenticationPrincipal ShopzyUserDetails principal) {
        return ApiResponse.ok("Cart cleared", cartService.clearCart(principal.getUserId()));
    }

    @PostMapping("/coupon")
    @Operation(summary = "Validate and apply a promotional coupon to the shopping cart")
    public ApiResponse<CartDto> applyCoupon(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @Valid @RequestBody ApplyCouponRequest request
    ) {
        return ApiResponse.ok("Coupon applied", cartService.applyCoupon(principal.getUserId(), request.code()));
    }

    @DeleteMapping("/coupon")
    @Operation(summary = "Remove applied coupon from the shopping cart")
    public ApiResponse<CartDto> removeCoupon(@AuthenticationPrincipal ShopzyUserDetails principal) {
        return ApiResponse.ok("Coupon removed", cartService.removeCoupon(principal.getUserId()));
    }
}
