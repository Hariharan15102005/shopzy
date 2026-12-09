package com.shopzy.wishlist.controller;

import com.shopzy.common.dto.ApiResponse;
import com.shopzy.security.ShopzyUserDetails;
import com.shopzy.wishlist.dto.AddWishlistItemRequest;
import com.shopzy.wishlist.dto.MoveToCartResponse;
import com.shopzy.wishlist.dto.WishlistDto;
import com.shopzy.wishlist.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/wishlist")
@Tag(name = "Wishlist", description = "Customer wishlist management and move-to-cart workflows")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    @Operation(summary = "View customer wishlist with live stock availability")
    public ApiResponse<WishlistDto> getWishlist(@AuthenticationPrincipal ShopzyUserDetails principal) {
        return ApiResponse.ok("Wishlist retrieved", wishlistService.getWishlist(principal.getUserId()));
    }

    @PostMapping("/items")
    @Operation(summary = "Add a product to the customer wishlist")
    public ApiResponse<WishlistDto> addItem(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @Valid @RequestBody AddWishlistItemRequest request
    ) {
        return ApiResponse.ok("Added to wishlist", wishlistService.addItem(principal.getUserId(), request.productId()));
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Remove a product from the customer wishlist")
    public ApiResponse<WishlistDto> removeItem(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable Long productId
    ) {
        return ApiResponse.ok("Removed from wishlist", wishlistService.removeItem(principal.getUserId(), productId));
    }

    @PostMapping("/items/{productId}/move-to-cart")
    @Operation(summary = "Move a wishlist item to the shopping cart after validating stock")
    public ApiResponse<MoveToCartResponse> moveToCart(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable Long productId
    ) {
        return ApiResponse.ok(
                "Moved item to shopping cart",
                wishlistService.moveToCart(principal.getUserId(), productId)
        );
    }
}
