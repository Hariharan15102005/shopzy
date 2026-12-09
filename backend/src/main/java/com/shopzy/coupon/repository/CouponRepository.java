package com.shopzy.coupon.repository;

import com.shopzy.coupon.entity.Coupon;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRepository extends JpaRepository<Coupon, Long> {

    @EntityGraph(attributePaths = {"restrictedCategory"})
    Optional<Coupon> findByCodeIgnoreCase(String code);

    @EntityGraph(attributePaths = {"restrictedCategory"})
    List<Coupon> findByActiveTrueOrderByMinPurchaseAmountAscIdAsc();

    boolean existsByCodeIgnoreCase(String code);
}
