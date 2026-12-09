package com.shopzy.wishlist.dto;

import java.util.List;

public record WishlistDto(
        Long id,
        List<WishlistItemDto> items,
        int totalItems
) {
}
