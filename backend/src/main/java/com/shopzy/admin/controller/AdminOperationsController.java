package com.shopzy.admin.controller;

import com.shopzy.admin.dto.AdminDtos.AdminRefundDto;
import com.shopzy.admin.dto.AdminDtos.AdminReturnDto;
import com.shopzy.admin.dto.AdminDtos.StoreSettingDto;
import com.shopzy.admin.dto.AdminRequests.ProcessReturnRequest;
import com.shopzy.admin.dto.AdminRequests.UpdateSettingsRequest;
import com.shopzy.admin.entity.AuditLog;
import com.shopzy.admin.service.AdminManagementService;
import com.shopzy.admin.service.AuditLogService;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.order.entity.ReturnStatus;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Operations", description = "Returns, refunds, store settings, and audit logs")
public class AdminOperationsController {

    private final AdminManagementService managementService;
    private final AuditLogService auditLogService;

    public AdminOperationsController(
            AdminManagementService managementService,
            AuditLogService auditLogService
    ) {
        this.managementService = managementService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/returns")
    @Operation(summary = "List return requests")
    public ApiResponse<PagedResponse<AdminReturnDto>> listReturns(
            @RequestParam(required = false) ReturnStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ApiResponse.ok("Returns retrieved", managementService.listReturns(status, page, size));
    }

    @PatchMapping("/returns/{returnReference}/process")
    @Operation(summary = "Approve, pick up, complete (restocking), or reject a return request")
    public ApiResponse<AdminReturnDto> processReturn(
            @PathVariable String returnReference,
            @Valid @RequestBody ProcessReturnRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Return request processed", managementService.processReturn(returnReference, request, principal));
    }

    @GetMapping("/refunds")
    @Operation(summary = "List processed and initiated refunds")
    public ApiResponse<PagedResponse<AdminRefundDto>> listRefunds(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ApiResponse.ok("Refunds retrieved", managementService.listRefunds(page, size));
    }

    @PostMapping("/refunds/{orderReference}/issue")
    @Operation(summary = "Issue and process a refund for a returned or cancelled order")
    public ApiResponse<Void> issueRefund(
            @PathVariable String orderReference,
            @RequestParam(required = false) String notes,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        managementService.issueRefundForOrder(orderReference, notes, principal);
        return ApiResponse.ok("Refund processed successfully", null);
    }

    @GetMapping("/settings")
    @Operation(summary = "List platform store settings")
    public ApiResponse<List<StoreSettingDto>> listSettings() {
        return ApiResponse.ok("Store settings retrieved", managementService.listSettings());
    }

    @PutMapping("/settings")
    @Operation(summary = "Update platform store settings")
    public ApiResponse<List<StoreSettingDto>> updateSettings(
            @Valid @RequestBody UpdateSettingsRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok("Store settings updated", managementService.updateSettings(request, principal));
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "Search and paginate admin audit logs")
    public ApiResponse<PagedResponse<AuditLog>> listAuditLogs(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok("Audit logs retrieved", auditLogService.search(entityType, q, page, size));
    }
}
