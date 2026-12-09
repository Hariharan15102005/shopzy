package com.shopzy.catalog.repository;

import com.shopzy.catalog.entity.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @Override
    @EntityGraph(attributePaths = {"brand", "category", "category.parent"})
    Page<Product> findAll(Specification<Product> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"brand", "category", "category.parent"})
    Optional<Product> findByIdAndActiveTrue(Long id);

    @EntityGraph(attributePaths = {"brand", "category", "category.parent"})
    Optional<Product> findBySlugAndActiveTrue(String slug);

    @EntityGraph(attributePaths = {"brand", "category", "category.parent"})
    Optional<Product> findWithDetailsById(Long id);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySlugIgnoreCase(String slug);

    @EntityGraph(attributePaths = {"brand", "category", "category.parent"})
    @Query("""
            SELECT p FROM Product p
            WHERE (:q IS NULL OR :q = ''
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.brand.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.category.name) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:activeOnly IS NULL OR p.active = :activeOnly)
            ORDER BY p.updatedAt DESC, p.id DESC
            """)
    Page<Product> searchForAdmin(
            @Param("q") String q,
            @Param("activeOnly") Boolean activeOnly,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"brand", "category", "category.parent"})
    List<Product> findTop8ByActiveTrueOrderBySoldCountDescRatingAverageDesc();

    @EntityGraph(attributePaths = {"brand", "category", "category.parent"})
    @Query("""
            SELECT p FROM Product p
            WHERE p.active = true
              AND p.id <> :excludeId
              AND (p.category.id = :categoryId OR p.category.parent.id = :parentCategoryId)
            ORDER BY p.soldCount DESC, p.ratingAverage DESC
            """)
    List<Product> findRelatedProducts(
            @Param("excludeId") Long excludeId,
            @Param("categoryId") Long categoryId,
            @Param("parentCategoryId") Long parentCategoryId,
            Pageable pageable
    );
}
