package com.shopzy.order.controller;

import com.shopzy.admin.service.AuditLogService;
import com.shopzy.common.dto.ApiResponse;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.order.dto.OrderDetailDto;
import com.shopzy.order.dto.OrderSummaryDto;
import com.shopzy.order.dto.UpdateOrderStatusRequest;
import com.shopzy.order.entity.OrderStatus;
import com.shopzy.order.service.OrderService;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Order Transitions", description = "Admin order listing and enforced fulfillment/return/refund status transitions")
public class AdminOrderController {

    private final OrderService orderService;
    private final AuditLogService auditLogService;

    public AdminOrderController(OrderService orderService, AuditLogService auditLogService) {
        this.orderService = orderService;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @Operation(summary = "List and filter all customer orders")
    public ApiResponse<PagedResponse<OrderSummaryDto>> listOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ApiResponse.ok("Orders retrieved", orderService.listOrdersForAdmin(status, q, page, size));
    }

    @GetMapping("/{orderReference}")
    @Operation(summary = "View full order details as admin")
    public ApiResponse<OrderDetailDto> getOrder(@PathVariable String orderReference) {
        return ApiResponse.ok("Order details retrieved", orderService.getOrderDetailForAdmin(orderReference));
    }

    @PatchMapping("/{orderReference}/status")
    @Operation(summary = "Advance or transition an order status while enforcing valid state machine rules")
    public ApiResponse<OrderDetailDto> updateOrderStatus(
            @PathVariable String orderReference,
            @Valid @RequestBody UpdateOrderStatusRequest request,
            @AuthenticationPrincipal ShopzyUserDetails principal
    ) {
        OrderDetailDto updated = orderService.transitionOrderStatus(orderReference, request, principal.getUserId());
        auditLogService.record(principal, "ORDER_STATUS_UPDATED", "ORDER", orderReference,
                "nextStatus=" + updated.status());
        return ApiResponse.ok("Order status updated", updated);
    }
}
