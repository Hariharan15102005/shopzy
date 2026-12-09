package com.shopzy.admin.repository;

import com.shopzy.admin.entity.Promotion;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    @EntityGraph(attributePaths = {"targetCategory"})
    List<Promotion> findAllByOrderByCreatedAtDescIdDesc();

    boolean existsByCodeIgnoreCase(String code);
}
