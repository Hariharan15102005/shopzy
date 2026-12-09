package com.shopzy.brand.repository;

import com.shopzy.brand.entity.Brand;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BrandRepository extends JpaRepository<Brand, Long> {

    List<Brand> findByActiveTrueOrderByNameAsc();

    List<Brand> findAllByOrderByNameAsc();

    boolean existsBySlugIgnoreCase(String slug);

    boolean existsByNameIgnoreCase(String name);

    @Query("""
            SELECT p.brand.id, COUNT(p.id)
            FROM Product p
            WHERE p.active = true
            GROUP BY p.brand.id
            """)
    List<Object[]> countActiveProductsByBrandId();

    @Query("""
            SELECT DISTINCT b FROM Brand b
            JOIN Product p ON p.brand = b
            LEFT JOIN p.category c
            LEFT JOIN c.parent parentCat
            WHERE b.active = true AND p.active = true
              AND (c.slug = :categorySlug OR parentCat.slug = :categorySlug)
            ORDER BY b.name ASC
            """)
    List<Brand> findActiveByCategorySlug(@Param("categorySlug") String categorySlug);
}
