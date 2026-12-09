package com.shopzy.wishlist.dto;

import com.shopzy.cart.dto.CartDto;

public record MoveToCartResponse(
        WishlistDto wishlist,
        CartDto cart
) {
}
