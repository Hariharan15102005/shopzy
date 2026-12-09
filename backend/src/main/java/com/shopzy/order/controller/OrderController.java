package com.shopzy.order.controller;

import com.shopzy.common.dto.ApiResponse;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.order.dto.CancelOrderRequest;
import com.shopzy.order.dto.CompletePaymentRequest;
import com.shopzy.order.dto.CreateReturnRequest;
import com.shopzy.order.dto.InvoiceDto;
import com.shopzy.order.dto.OrderDetailDto;
import com.shopzy.order.dto.OrderSummaryDto;
import com.shopzy.order.service.OrderService;
import com.shopzy.security.ShopzyUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Customer order history, tracking, cancellation, returns, and invoices")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ORDER_CREATE')")
    @Operation(summary = "List authenticated customer's order history")
    public ApiResponse<PagedResponse<OrderSummaryDto>> listOrders(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.ok("Orders retrieved", orderService.listOrders(principal.getUserId(), page, size));
    }

    @GetMapping("/{orderReference}")
    @PreAuthorize("hasAuthority('ORDER_CREATE')")
    @Operation(summary = "Get full order details, tracking timeline, payment, return, and refund status")
    public ApiResponse<OrderDetailDto> getOrderDetail(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable String orderReference
    ) {
        return ApiResponse.ok(
                "Order details retrieved",
                orderService.getOrderDetail(principal.getUserId(), orderReference)
        );
    }

    @PostMapping("/{orderReference}/complete-payment")
    @PreAuthorize("hasAuthority('ORDER_CREATE')")
    @Operation(summary = "Complete a pending simulated online payment for an existing order")
    public ApiResponse<OrderDetailDto> completePendingPayment(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable String orderReference,
            @Valid @RequestBody(required = false) CompletePaymentRequest request
    ) {
        return ApiResponse.ok(
                "Payment confirmed",
                orderService.completePendingPayment(principal.getUserId(), orderReference, request)
        );
    }

    @PostMapping("/{orderReference}/cancel")
    @PreAuthorize("hasAuthority('ORDER_CREATE')")
    @Operation(summary = "Cancel an eligible order and release inventory / trigger refund if paid")
    public ApiResponse<OrderDetailDto> cancelOrder(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable String orderReference,
            @Valid @RequestBody CancelOrderRequest request
    ) {
        return ApiResponse.ok(
                "Order cancelled successfully",
                orderService.cancelOrder(principal.getUserId(), orderReference, request)
        );
    }

    @PostMapping("/{orderReference}/return")
    @PreAuthorize("hasAuthority('ORDER_CREATE')")
    @Operation(summary = "Submit a return request for an eligible delivered order")
    public ApiResponse<OrderDetailDto> requestReturn(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable String orderReference,
            @Valid @RequestBody CreateReturnRequest request
    ) {
        return ApiResponse.ok(
                "Return request submitted",
                orderService.requestReturn(principal.getUserId(), orderReference, request)
        );
    }

    @GetMapping("/{orderReference}/invoice")
    @PreAuthorize("hasAuthority('ORDER_CREATE')")
    @Operation(summary = "Get structured tax invoice data for an order")
    public ApiResponse<InvoiceDto> getInvoice(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable String orderReference
    ) {
        return ApiResponse.ok(
                "Invoice generated",
                orderService.getInvoice(principal.getUserId(), orderReference)
        );
    }

    @GetMapping("/{orderReference}/invoice/download")
    @PreAuthorize("hasAuthority('ORDER_CREATE')")
    @Operation(summary = "Download printable tax invoice file")
    public ResponseEntity<byte[]> downloadInvoice(
            @AuthenticationPrincipal ShopzyUserDetails principal,
            @PathVariable String orderReference
    ) {
        String content = orderService.renderPrintableInvoiceText(principal.getUserId(), orderReference);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setContentDisposition(
                ContentDisposition.attachment().filename("invoice-" + orderReference + ".txt").build()
        );
        return ResponseEntity.ok().headers(headers).body(content.getBytes(StandardCharsets.UTF_8));
    }
}
