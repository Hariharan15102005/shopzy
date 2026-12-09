package com.shopzy.order.repository;

import com.shopzy.order.entity.Order;
import com.shopzy.order.entity.OrderStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByUserIdOrderByCreatedAtDescIdDesc(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Order> findByOrderReferenceAndUserId(String orderReference, Long userId);

    @EntityGraph(attributePaths = {"items", "items.product", "user"})
    Optional<Order> findByOrderReference(String orderReference);

    @EntityGraph(attributePaths = {"items"})
    Optional<Order> findByUserIdAndIdempotencyKey(Long userId, String idempotencyKey);

    boolean existsByUserIdAndStatusNot(Long userId, OrderStatus status);

    @EntityGraph(attributePaths = {"user"})
    @Query("""
            SELECT o FROM Order o
            WHERE (:status IS NULL OR o.status = :status)
              AND (:q IS NULL OR :q = ''
                   OR LOWER(o.orderReference) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(o.shippingFullName) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(o.user.email) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY o.createdAt DESC, o.id DESC
            """)
    Page<Order> searchForAdmin(
            @Param("status") OrderStatus status,
            @Param("q") String q,
            Pageable pageable
    );

    @Query("SELECT o.user.id, COUNT(o) FROM Order o WHERE o.user.id IN :userIds GROUP BY o.user.id")
    List<Object[]> countOrdersByUserIds(@Param("userIds") Collection<Long> userIds);

    @EntityGraph(attributePaths = {"items", "items.product", "items.product.category", "items.product.category.parent", "user"})
    List<Order> findAllByOrderByCreatedAtDescIdDesc();

    long countByUserId(Long userId);
}
