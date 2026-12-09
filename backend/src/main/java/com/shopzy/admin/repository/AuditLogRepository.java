package com.shopzy.admin.repository;

import com.shopzy.admin.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query("""
            SELECT a FROM AuditLog a
            WHERE (:entityType IS NULL OR :entityType = '' OR UPPER(a.entityType) = UPPER(:entityType))
              AND (:q IS NULL OR :q = ''
                   OR LOWER(a.action) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(a.actorEmail) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(a.entityId) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(COALESCE(a.details, '')) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY a.createdAt DESC, a.id DESC
            """)
    Page<AuditLog> searchLogs(
            @Param("entityType") String entityType,
            @Param("q") String q,
            Pageable pageable
    );
}
