package com.shopzy.order.service;

import com.shopzy.common.dto.PagedResponse;
import com.shopzy.exception.ConflictException;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.inventory.dto.StockAdjustmentRequest;
import com.shopzy.inventory.service.InventoryService;
import com.shopzy.order.dto.CancelOrderRequest;
import com.shopzy.order.dto.CompletePaymentRequest;
import com.shopzy.order.dto.CreateReturnRequest;
import com.shopzy.order.dto.InvoiceDto;
import com.shopzy.order.dto.OrderDetailDto;
import com.shopzy.order.dto.OrderItemDto;
import com.shopzy.order.dto.OrderSummaryDto;
import com.shopzy.order.dto.UpdateOrderStatusRequest;
import com.shopzy.order.entity.Order;
import com.shopzy.order.entity.OrderItem;
import com.shopzy.order.entity.OrderStatus;
import com.shopzy.order.entity.ReturnRequest;
import com.shopzy.order.entity.ReturnStatus;
import com.shopzy.order.mapper.OrderMapper;
import com.shopzy.order.repository.OrderRepository;
import com.shopzy.order.repository.ReturnRequestRepository;
import com.shopzy.payment.entity.Payment;
import com.shopzy.payment.entity.Refund;
import com.shopzy.payment.repository.PaymentRepository;
import com.shopzy.payment.repository.RefundRepository;
import com.shopzy.payment.service.PaymentService;
import com.shopzy.shipment.entity.Shipment;
import com.shopzy.shipment.entity.ShipmentStatus;
import com.shopzy.shipment.repository.ShipmentRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final long RETURN_WINDOW_DAYS = 10L;

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ShipmentRepository shipmentRepository;
    private final ReturnRequestRepository returnRequestRepository;
    private final RefundRepository refundRepository;
    private final PaymentService paymentService;
    private final InventoryService inventoryService;
    private final OrderMapper orderMapper;

    public OrderService(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            ShipmentRepository shipmentRepository,
            ReturnRequestRepository returnRequestRepository,
            RefundRepository refundRepository,
            PaymentService paymentService,
            InventoryService inventoryService,
            OrderMapper orderMapper
    ) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.shipmentRepository = shipmentRepository;
        this.returnRequestRepository = returnRequestRepository;
        this.refundRepository = refundRepository;
        this.paymentService = paymentService;
        this.inventoryService = inventoryService;
        this.orderMapper = orderMapper;
    }

    @Transactional(readOnly = true)
    public PagedResponse<OrderSummaryDto> listOrders(Long userId, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 30);
        Page<Order> pageResult = orderRepository.findByUserIdOrderByCreatedAtDescIdDesc(
                userId, PageRequest.of(safePage, safeSize));
        return mapSummaryPage(pageResult);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OrderSummaryDto> listOrdersForAdmin(OrderStatus status, String q, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        Page<Order> pageResult = orderRepository.searchForAdmin(
                status, q, PageRequest.of(safePage, safeSize));
        return mapSummaryPage(pageResult);
    }

    private PagedResponse<OrderSummaryDto> mapSummaryPage(Page<Order> ordersPage) {
        List<Long> orderIds = ordersPage.getContent().stream().map(Order::getId).toList();
        Map<Long, Payment> payments = orderIds.isEmpty()
                ? Map.of()
                : paymentRepository.findByOrderIdIn(orderIds).stream()
                        .collect(Collectors.toMap(p -> p.getOrder().getId(), Function.identity(), (a, b) -> a));
        Map<Long, Shipment> shipments = orderIds.isEmpty()
                ? Map.of()
                : shipmentRepository.findByOrderIdIn(orderIds).stream()
                        .collect(Collectors.toMap(s -> s.getOrder().getId(), Function.identity(), (a, b) -> a));
        Page<OrderSummaryDto> dtoPage = ordersPage.map(order -> orderMapper.toSummaryDto(
                order, payments.get(order.getId()), shipments.get(order.getId())));
        return PagedResponse.from(dtoPage);
    }

    @Transactional(readOnly = true)
    public OrderDetailDto getOrderDetailForAdmin(String orderReference) {
        Order order = orderRepository.findByOrderReference(orderReference)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderReference));
        return assembleDetail(order);
    }

    @Transactional(readOnly = true)
    public OrderDetailDto getOrderDetail(Long userId, String orderReference) {
        Order order = orderRepository.findByOrderReferenceAndUserId(orderReference, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderReference));
        return assembleDetail(order);
    }

    @Transactional
    public OrderDetailDto completePendingPayment(
            Long userId,
            String orderReference,
            CompletePaymentRequest request
    ) {
        Order order = orderRepository.findByOrderReferenceAndUserId(orderReference, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderReference));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ConflictException("Order is not awaiting payment confirmation");
        }

        paymentService.completePendingPayment(
                order,
                request != null ? request.simulateOutcome() : "SUCCESS",
                request != null ? request.sandboxVpa() : null,
                request != null ? request.cardLast4Label() : null
        );

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        shipmentRepository.findByOrderId(order.getId()).ifPresent(shipment -> {
            shipment.setTrackingNotes("Payment confirmed; order queued for fulfillment");
            shipmentRepository.save(shipment);
        });

        return assembleDetail(order);
    }

    @Transactional
    public OrderDetailDto cancelOrder(Long userId, String orderReference, CancelOrderRequest request) {
        Order order = orderRepository.findByOrderReferenceAndUserId(orderReference, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderReference));

        if (!order.getStatus().isCancellable()) {
            throw new ConflictException(
                    "Order in status " + order.getStatus() + " is no longer eligible for cancellation"
            );
        }

        // Release reserved inventory back to available stock
        for (OrderItem item : order.getItems()) {
            inventoryService.releaseReservedStock(
                    item.getProduct().getId(),
                    item.getQuantity(),
                    "ORDER_CANCEL",
                    order.getOrderReference(),
                    userId
            );
        }

        Instant now = Instant.now();
        order.setCancellationReason(request.reason().trim());
        order.setCancelledAt(now);

        boolean refunded = paymentService.handleCancellation(order, "Order cancelled: " + request.reason().trim());
        order.setStatus(refunded ? OrderStatus.REFUNDED : OrderStatus.CANCELLED);
        orderRepository.save(order);

        shipmentRepository.findByOrderId(order.getId()).ifPresent(shipment -> {
            shipment.setStatus(ShipmentStatus.CANCELLED);
            shipment.setTrackingNotes("Shipment cancelled per customer request");
            shipmentRepository.save(shipment);
        });

        return assembleDetail(order);
    }

    @Transactional
    public OrderDetailDto requestReturn(Long userId, String orderReference, CreateReturnRequest request) {
        Order order = orderRepository.findByOrderReferenceAndUserId(orderReference, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderReference));

        if (!order.getStatus().isReturnable()) {
            throw new ConflictException("Only delivered orders are eligible for return");
        }
        if (returnRequestRepository.findByOrderId(order.getId()).isPresent()) {
            throw new ConflictException("A return request has already been submitted for this order");
        }
        if (order.getDeliveredAt() != null
                && order.getDeliveredAt().plus(RETURN_WINDOW_DAYS, ChronoUnit.DAYS).isBefore(Instant.now())) {
            throw new ConflictException("The 10-day return window for this order has expired");
        }

        ReturnRequest rr = new ReturnRequest();
        rr.setOrder(order);
        rr.setUser(order.getUser());
        rr.setReturnReference("RET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        rr.setReason(request.reason().trim());
        rr.setComments(request.comments() != null ? request.comments().trim() : null);
        rr.setStatus(ReturnStatus.REQUESTED);
        returnRequestRepository.save(rr);

        order.setStatus(OrderStatus.RETURN_REQUESTED);
        orderRepository.save(order);

        shipmentRepository.findByOrderId(order.getId()).ifPresent(shipment -> {
            shipment.setStatus(ShipmentStatus.RETURN_PICKUP);
            shipment.setTrackingNotes("Return pickup scheduled");
            shipmentRepository.save(shipment);
        });

        return assembleDetail(order);
    }

    @Transactional
    public OrderDetailDto transitionOrderStatus(
            String orderReference,
            UpdateOrderStatusRequest request,
            Long actorUserId
    ) {
        Order order = orderRepository.findByOrderReference(orderReference)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderReference));

        OrderStatus current = order.getStatus();
        OrderStatus next = request.nextStatus();
        if (!current.canTransitionTo(next)) {
            throw new ConflictException("Invalid order status transition from " + current + " to " + next);
        }

        Shipment shipment = shipmentRepository.findByOrderId(order.getId()).orElse(null);
        Instant now = Instant.now();

        switch (next) {
            case PROCESSING -> {
                if (shipment != null) {
                    shipment.setStatus(ShipmentStatus.PACKED);
                    shipment.setTrackingNotes(resolveNotes(request.trackingNotes(), "Order packed and ready for carrier"));
                }
            }
            case SHIPPED -> {
                if (shipment != null) {
                    shipment.setStatus(ShipmentStatus.IN_TRANSIT);
                    shipment.setShippedAt(now);
                    shipment.setTrackingNotes(resolveNotes(request.trackingNotes(), "Handed over to carrier"));
                }
            }
            case OUT_FOR_DELIVERY -> {
                if (shipment != null) {
                    shipment.setStatus(ShipmentStatus.OUT_FOR_DELIVERY);
                    shipment.setOutForDeliveryAt(now);
                    shipment.setTrackingNotes(resolveNotes(request.trackingNotes(), "Out for delivery with local courier"));
                }
            }
            case DELIVERED -> {
                order.setDeliveredAt(now);
                for (OrderItem item : order.getItems()) {
                    inventoryService.commitReservedStock(
                            item.getProduct().getId(),
                            item.getQuantity(),
                            "ORDER_DELIVERED",
                            order.getOrderReference(),
                            actorUserId
                    );
                }
                paymentService.markCodCollectedOnDelivery(order);
                if (shipment != null) {
                    shipment.setStatus(ShipmentStatus.DELIVERED);
                    shipment.setDeliveredAt(now);
                    shipment.setTrackingNotes(resolveNotes(request.trackingNotes(), "Delivered successfully"));
                }
            }
            case RETURNED -> {
                ReturnRequest rr = returnRequestRepository.findByOrderId(order.getId())
                        .orElseThrow(() -> new ConflictException("No return request found for order"));
                rr.setStatus(ReturnStatus.COMPLETED);
                rr.setResolvedAt(now);
                returnRequestRepository.save(rr);

                for (OrderItem item : order.getItems()) {
                    inventoryService.adjustStock(
                            item.getProduct().getId(),
                            new StockAdjustmentRequest(item.getQuantity(), null, "Restocked from return " + order.getOrderReference()),
                            actorUserId
                    );
                }
                if (shipment != null) {
                    shipment.setTrackingNotes(resolveNotes(request.trackingNotes(), "Returned items received at warehouse"));
                }
            }
            case REFUNDED -> {
                ReturnRequest rr = returnRequestRepository.findByOrderId(order.getId()).orElse(null);
                paymentService.processRefundForReturn(
                        order,
                        rr,
                        resolveNotes(request.trackingNotes(), "Refund processed for order " + order.getOrderReference())
                );
            }
            case CANCELLED -> {
                for (OrderItem item : order.getItems()) {
                    inventoryService.releaseReservedStock(
                            item.getProduct().getId(),
                            item.getQuantity(),
                            "ORDER_ADMIN_CANCEL",
                            order.getOrderReference(),
                            actorUserId
                    );
                }
                order.setCancelledAt(now);
                order.setCancellationReason(resolveNotes(request.trackingNotes(), "Cancelled by store administration"));
                boolean refunded = paymentService.handleCancellation(order, order.getCancellationReason());
                if (refunded) {
                    next = OrderStatus.REFUNDED;
                }
                if (shipment != null) {
                    shipment.setStatus(ShipmentStatus.CANCELLED);
                }
            }
            default -> {
                // Validated transition with no extra side effect
            }
        }

        order.setStatus(next);
        orderRepository.save(order);
        if (shipment != null) {
            shipmentRepository.save(shipment);
        }
        return assembleDetail(order);
    }

    @Transactional(readOnly = true)
    public InvoiceDto getInvoice(Long userId, String orderReference) {
        Order order = orderRepository.findByOrderReferenceAndUserId(orderReference, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderReference));
        Payment payment = paymentRepository.findByOrderId(order.getId()).orElse(null);
        return orderMapper.toInvoiceDto(order, payment);
    }

    @Transactional(readOnly = true)
    public String renderPrintableInvoiceText(Long userId, String orderReference) {
        InvoiceDto inv = getInvoice(userId, orderReference);
        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("                 SHOPZY TAX INVOICE (INR)\n");
        sb.append("============================================================\n");
        sb.append("Invoice No   : ").append(inv.invoiceNumber()).append('\n');
        sb.append("Order Ref    : ").append(inv.orderReference()).append('\n');
        sb.append("Issued At    : ").append(inv.issuedAt()).append('\n');
        sb.append("Customer     : ").append(inv.customerName()).append(" (").append(inv.customerEmail()).append(")\n");
        sb.append("Ship To      : ").append(inv.shippingAddress().fullName()).append(", ")
                .append(inv.shippingAddress().addressLine1()).append(", ")
                .append(inv.shippingAddress().city()).append(", ")
                .append(inv.shippingAddress().state()).append(" - ")
                .append(inv.shippingAddress().postalCode()).append('\n');
        sb.append("Payment      : ").append(inv.paymentMethod()).append(" [").append(inv.paymentStatus()).append("]\n");
        if (inv.transactionReference() != null) {
            sb.append("Tx Reference : ").append(inv.transactionReference()).append('\n');
        }
        sb.append("------------------------------------------------------------\n");
        for (OrderItemDto item : inv.items()) {
            sb.append(String.format("%s x%d  @ ₹%s = ₹%s%n",
                    item.productName(), item.quantity(), item.unitPrice(), item.lineTotal()));
        }
        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("Subtotal        : ₹%s%n", inv.subtotal()));
        sb.append(String.format("Coupon Discount : -₹%s%n", inv.couponDiscount()));
        sb.append(String.format("Shipping Fee    : ₹%s%n", inv.shippingFee()));
        sb.append(String.format("GST (%s%%)    : ₹%s%n", inv.taxRatePercent(), inv.taxAmount()));
        sb.append(String.format("GRAND TOTAL     : ₹%s%n", inv.grandTotal()));
        sb.append("============================================================\n");
        return sb.toString();
    }

    private OrderDetailDto assembleDetail(Order order) {
        Payment payment = paymentRepository.findByOrderId(order.getId()).orElse(null);
        Shipment shipment = shipmentRepository.findByOrderId(order.getId()).orElse(null);
        ReturnRequest rr = returnRequestRepository.findByOrderId(order.getId()).orElse(null);
        List<Refund> refunds = refundRepository.findByOrderIdOrderByInitiatedAtDesc(order.getId());
        return orderMapper.toDetailDto(order, payment, shipment, rr, refunds);
    }

    private String resolveNotes(String provided, String fallback) {
        return (provided != null && !provided.isBlank()) ? provided.trim() : fallback;
    }
}
