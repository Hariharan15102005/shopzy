package com.shopzy.category.repository;

import com.shopzy.category.entity.Category;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @EntityGraph(attributePaths = {"children"})
    List<Category> findByParentIsNullAndActiveTrueOrderByDisplayOrderAscNameAsc();

    @EntityGraph(attributePaths = {"children", "parent"})
    Optional<Category> findBySlugAndActiveTrue(String slug);

    @EntityGraph(attributePaths = {"parent"})
    List<Category> findAllByOrderByDisplayOrderAscNameAsc();

    boolean existsBySlugIgnoreCase(String slug);

    @Query("""
            SELECT p.category.id, COUNT(p.id)
            FROM Product p
            WHERE p.active = true
            GROUP BY p.category.id
            """)
    List<Object[]> countActiveProductsByCategoryId();
}
