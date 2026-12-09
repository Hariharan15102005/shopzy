package com.shopzy.wishlist.dto;

import jakarta.validation.constraints.NotNull;

public record AddWishlistItemRequest(
        @NotNull(message = "Product ID is required")
        Long productId
) {
}
