package com.shopzy.inventory.controller;

import com.shopzy.admin.service.AuditLogService;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.inventory.dto.InventoryDto;
import com.shopzy.inventory.dto.InventoryTransactionDto;
import com.shopzy.inventory.dto.StockAdjustmentRequest;
import com.shopzy.inventory.dto.StockReservationRequest;
import com.shopzy.inventory.service.InventoryService;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/inventory")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Inventory", description = "Admin inventory management, stock adjustments, reservations, and audit history")
public class AdminInventoryController {

    private final InventoryService inventoryService;
    private final AuditLogService auditLogService;

    public AdminInventoryController(InventoryService inventoryService, AuditLogService auditLogService) {
        this.inventoryService = inventoryService;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @Operation(summary = "List inventory records (optionally filtered to low-stock items)")
    public ApiResponse<PagedResponse<InventoryDto>> listInventory(
            @RequestParam(defaultValue = "false") boolean lowStockOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok("Inventory list retrieved", inventoryService.listInventory(lowStockOnly, page, size));
    }

    @GetMapping("/{productId}/transactions")
    @Operation(summary = "View inventory transaction history for a product")
    public ApiResponse<PagedResponse<InventoryTransactionDto>> getTransactions(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok("Inventory transactions retrieved", inventoryService.getTransactions(productId, page, size));
    }

    @PostMapping("/{productId}/adjust")
    @Operation(summary = "Adjust available stock and/or low-stock threshold with transaction logging")
    public ApiResponse<InventoryDto> adjustStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockAdjustmentRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        InventoryDto adjusted = inventoryService.adjustStock(productId, request, principal.getUserId());
        auditLogService.record(principal, "INVENTORY_ADJUSTED", "INVENTORY", String.valueOf(productId),
                "delta=" + request.delta() + ", available=" + adjusted.availableStock());
        return ApiResponse.ok("Inventory adjusted successfully", adjusted);
    }

    @PostMapping("/{productId}/reserve")
    @Operation(summary = "Reserve available stock atomically using row-level locking")
    public ApiResponse<InventoryDto> reserveStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockReservationRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok(
                "Stock reserved successfully",
                inventoryService.reserveStock(
                        productId,
                        request.quantity(),
                        request.referenceType(),
                        request.referenceId(),
                        principal.getUserId()
                )
        );
    }

    @PostMapping("/{productId}/release")
    @Operation(summary = "Release reserved stock back to available inventory")
    public ApiResponse<InventoryDto> releaseStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockReservationRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        return ApiResponse.ok(
                "Reserved stock released",
                inventoryService.releaseReservedStock(
                        productId,
                        request.quantity(),
                        request.referenceType(),
                        request.referenceId(),
                        principal.getUserId()
                )
        );
    }
}
