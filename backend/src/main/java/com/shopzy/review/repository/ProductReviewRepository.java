package com.shopzy.review.repository;

import com.shopzy.review.entity.ProductReview;
import com.shopzy.review.entity.ReviewModerationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    @EntityGraph(attributePaths = {"product"})
    @Query("""
            SELECT r FROM ProductReview r
            WHERE (:status IS NULL OR r.moderationStatus = :status)
              AND (:q IS NULL OR :q = ''
                   OR LOWER(r.title) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(r.reviewerName) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(r.product.name) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY r.createdAt DESC, r.id DESC
            """)
    Page<ProductReview> searchForAdmin(
            @Param("status") ReviewModerationStatus status,
            @Param("q") String q,
            Pageable pageable
    );
}
