package com.shopzy.order.repository;

import com.shopzy.order.entity.ReturnRequest;
import com.shopzy.order.entity.ReturnStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

    Optional<ReturnRequest> findByOrderId(Long orderId);

    @EntityGraph(attributePaths = {"order", "user"})
    Optional<ReturnRequest> findByReturnReference(String returnReference);

    @EntityGraph(attributePaths = {"order", "user"})
    Page<ReturnRequest> findAllByOrderByRequestedAtDescIdDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"order", "user"})
    Page<ReturnRequest> findByStatusOrderByRequestedAtDescIdDesc(ReturnStatus status, Pageable pageable);
}
