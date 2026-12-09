package com.shopzy.admin.service;

import com.shopzy.admin.entity.AuditLog;
import com.shopzy.admin.repository.AuditLogRepository;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.security.ShopzyUserDetails;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void record(
            ShopzyUserDetails actor,
            String action,
            String entityType,
            String entityId,
            String details
    ) {
        AuditLog log = new AuditLog();
        log.setActorUserId(actor != null ? actor.getUserId() : null);
        log.setActorEmail(actor != null ? actor.getEmail() : "system@shopzy.in");
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetails(details);
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AuditLog> search(String entityType, String q, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        return PagedResponse.from(
                auditLogRepository.searchLogs(entityType, q, PageRequest.of(safePage, safeSize))
        );
    }
}
