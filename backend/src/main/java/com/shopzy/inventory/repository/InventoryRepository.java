package com.shopzy.inventory.repository;

import com.shopzy.inventory.entity.Inventory;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @EntityGraph(attributePaths = {"product"})
    @Override
    List<Inventory> findAll();

    @EntityGraph(attributePaths = {"product"})
    Optional<Inventory> findByProductId(Long productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i JOIN FETCH i.product WHERE i.product.id = :productId")
    Optional<Inventory> findByProductIdForUpdate(@Param("productId") Long productId);

    @EntityGraph(attributePaths = {"product"})
    Page<Inventory> findAllByOrderByAvailableStockAscIdAsc(Pageable pageable);

    @EntityGraph(attributePaths = {"product"})
    @Query("SELECT i FROM Inventory i WHERE i.availableStock <= i.lowStockThreshold ORDER BY i.availableStock ASC, i.id ASC")
    Page<Inventory> findLowStockItems(Pageable pageable);
}
