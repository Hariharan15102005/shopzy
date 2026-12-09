package com.shopzy.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record OrderDetailDto(
        Long id,
        String orderReference,
        String status,
        String deliveryOption,
        String paymentMethod,
        String couponCode,
        BigDecimal mrpTotal,
        BigDecimal productSavings,
        BigDecimal subtotal,
        BigDecimal couponDiscount,
        BigDecimal shippingFee,
        BigDecimal taxRatePercent,
        BigDecimal taxAmount,
        BigDecimal grandTotal,
        ShippingAddressSnapshotDto shippingAddress,
        List<OrderItemDto> items,
        PaymentInfoDto payment,
        ShipmentInfoDto shipment,
        List<TrackingStepDto> trackingTimeline,
        ReturnInfoDto returnRequest,
        List<RefundInfoDto> refunds,
        boolean cancellable,
        boolean returnable,
        boolean payable,
        String cancellationReason,
        Instant cancelledAt,
        Instant deliveredAt,
        Instant createdAt
) {
    public record PaymentInfoDto(
            String paymentMethod,
            String providerCode,
            boolean gatewayConfigured,
            String status,
            BigDecimal amount,
            String currency,
            String transactionReference,
            String maskedInstrument,
            Instant paidAt
    ) {
    }

    public record ShipmentInfoDto(
            String deliveryOption,
            String carrierName,
            String trackingNumber,
            String status,
            LocalDate estimatedDeliveryDate,
            Instant shippedAt,
            Instant outForDeliveryAt,
            Instant deliveredAt,
            String trackingNotes
    ) {
    }

    public record TrackingStepDto(
            String key,
            String label,
            String description,
            boolean completed,
            boolean current,
            Instant timestamp
    ) {
    }

    public record ReturnInfoDto(
            String returnReference,
            String reason,
            String comments,
            String status,
            Instant requestedAt,
            Instant resolvedAt
    ) {
    }

    public record RefundInfoDto(
            String refundReference,
            BigDecimal amount,
            String status,
            String reason,
            Instant initiatedAt,
            Instant processedAt
    ) {
    }
}
