package com.shopzy.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record InvoiceDto(
        String invoiceNumber,
        String orderReference,
        Instant issuedAt,
        String customerName,
        String customerEmail,
        ShippingAddressSnapshotDto shippingAddress,
        String paymentMethod,
        String paymentStatus,
        String transactionReference,
        List<OrderItemDto> items,
        BigDecimal subtotal,
        BigDecimal couponDiscount,
        BigDecimal shippingFee,
        BigDecimal taxRatePercent,
        BigDecimal taxAmount,
        BigDecimal grandTotal
) {
}
