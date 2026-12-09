package com.shopzy.wishlist.repository;

import com.shopzy.wishlist.entity.WishlistItem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    Optional<WishlistItem> findByWishlistUserIdAndProductId(Long userId, Long productId);
}
