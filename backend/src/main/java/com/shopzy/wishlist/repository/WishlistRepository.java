package com.shopzy.wishlist.repository;

import com.shopzy.wishlist.entity.Wishlist;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    @EntityGraph(attributePaths = {
            "items",
            "items.product",
            "items.product.brand",
            "items.product.category"
    })
    Optional<Wishlist> findWithItemsByUserId(Long userId);
}
