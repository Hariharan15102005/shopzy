package com.shopzy.cart.repository;

import com.shopzy.cart.entity.Cart;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {

    @EntityGraph(attributePaths = {
            "appliedCoupon",
            "appliedCoupon.restrictedCategory",
            "items",
            "items.product",
            "items.product.brand",
            "items.product.category",
            "items.product.category.parent",
            "items.variant"
    })
    Optional<Cart> findWithItemsByUserId(Long userId);
}
