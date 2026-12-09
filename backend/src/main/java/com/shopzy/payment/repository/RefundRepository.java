package com.shopzy.payment.repository;

import com.shopzy.payment.entity.Refund;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefundRepository extends JpaRepository<Refund, Long> {

    List<Refund> findByOrderIdOrderByInitiatedAtDesc(Long orderId);

    @EntityGraph(attributePaths = {"order", "order.user", "payment"})
    Page<Refund> findAllByOrderByInitiatedAtDescIdDesc(Pageable pageable);
}
