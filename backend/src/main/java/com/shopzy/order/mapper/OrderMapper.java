package com.shopzy.order.mapper;

import com.shopzy.order.dto.InvoiceDto;
import com.shopzy.order.dto.OrderDetailDto;
import com.shopzy.order.dto.OrderDetailDto.PaymentInfoDto;
import com.shopzy.order.dto.OrderDetailDto.RefundInfoDto;
import com.shopzy.order.dto.OrderDetailDto.ReturnInfoDto;
import com.shopzy.order.dto.OrderDetailDto.ShipmentInfoDto;
import com.shopzy.order.dto.OrderDetailDto.TrackingStepDto;
import com.shopzy.order.dto.OrderItemDto;
import com.shopzy.order.dto.OrderSummaryDto;
import com.shopzy.order.dto.ShippingAddressSnapshotDto;
import com.shopzy.order.entity.Order;
import com.shopzy.order.entity.OrderItem;
import com.shopzy.order.entity.OrderStatus;
import com.shopzy.order.entity.ReturnRequest;
import com.shopzy.payment.entity.Payment;
import com.shopzy.payment.entity.PaymentMethod;
import com.shopzy.payment.entity.PaymentStatus;
import com.shopzy.payment.entity.Refund;
import com.shopzy.shipment.entity.Shipment;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    private static final BigDecimal GST_RATE_PERCENT = new BigDecimal("18.00");

    public OrderSummaryDto toSummaryDto(Order order, Payment payment, Shipment shipment) {
        List<OrderItemDto> items = order.getItems().stream().map(this::toItemDto).toList();
        int totalQty = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
        return new OrderSummaryDto(
                order.getId(),
                order.getOrderReference(),
                order.getStatus().name(),
                totalQty,
                order.getGrandTotal(),
                order.getPaymentMethod(),
                payment != null ? payment.getStatus().name() : PaymentStatus.PENDING.name(),
                order.getDeliveryOption().name(),
                shipment != null ? shipment.getEstimatedDeliveryDate() : null,
                order.getCreatedAt(),
                items
        );
    }

    public OrderDetailDto toDetailDto(
            Order order,
            Payment payment,
            Shipment shipment,
            ReturnRequest returnRequest,
            List<Refund> refunds
    ) {
        ShippingAddressSnapshotDto addressDto = new ShippingAddressSnapshotDto(
                order.getShippingFullName(),
                order.getShippingPhone(),
                order.getShippingAddressLine1(),
                order.getShippingAddressLine2(),
                order.getShippingLandmark(),
                order.getShippingCity(),
                order.getShippingState(),
                order.getShippingPostalCode(),
                order.getShippingCountry(),
                order.getShippingAddressType()
        );

        PaymentInfoDto paymentDto = payment != null
                ? new PaymentInfoDto(
                        payment.getPaymentMethod().name(),
                        payment.getProviderCode(),
                        Boolean.TRUE.equals(payment.getGatewayConfigured()),
                        payment.getStatus().name(),
                        payment.getAmount(),
                        payment.getCurrency(),
                        payment.getTransactionReference(),
                        payment.getMaskedInstrument(),
                        payment.getPaidAt()
                )
                : null;

        ShipmentInfoDto shipmentDto = shipment != null
                ? new ShipmentInfoDto(
                        shipment.getDeliveryOption().name(),
                        shipment.getCarrierName(),
                        shipment.getTrackingNumber(),
                        shipment.getStatus().name(),
                        shipment.getEstimatedDeliveryDate(),
                        shipment.getShippedAt(),
                        shipment.getOutForDeliveryAt(),
                        shipment.getDeliveredAt(),
                        shipment.getTrackingNotes()
                )
                : null;

        ReturnInfoDto returnDto = returnRequest != null
                ? new ReturnInfoDto(
                        returnRequest.getReturnReference(),
                        returnRequest.getReason(),
                        returnRequest.getComments(),
                        returnRequest.getStatus().name(),
                        returnRequest.getRequestedAt(),
                        returnRequest.getResolvedAt()
                )
                : null;

        List<RefundInfoDto> refundDtos = refunds.stream()
                .map(r -> new RefundInfoDto(
                        r.getRefundReference(),
                        r.getAmount(),
                        r.getStatus().name(),
                        r.getReason(),
                        r.getInitiatedAt(),
                        r.getProcessedAt()
                ))
                .toList();

        boolean payable = order.getStatus() == OrderStatus.PENDING
                && payment != null
                && payment.getPaymentMethod() != PaymentMethod.COD
                && payment.getStatus() == PaymentStatus.PENDING;

        return new OrderDetailDto(
                order.getId(),
                order.getOrderReference(),
                order.getStatus().name(),
                order.getDeliveryOption().name(),
                order.getPaymentMethod(),
                order.getCouponCode(),
                order.getMrpTotal(),
                order.getProductSavings(),
                order.getSubtotal(),
                order.getCouponDiscount(),
                order.getShippingFee(),
                order.getTaxRatePercent() != null ? order.getTaxRatePercent() : GST_RATE_PERCENT,
                order.getTaxAmount(),
                order.getGrandTotal(),
                addressDto,
                order.getItems().stream().map(this::toItemDto).toList(),
                paymentDto,
                shipmentDto,
                buildTimeline(order, shipment, returnRequest, refunds),
                returnDto,
                refundDtos,
                order.getStatus().isCancellable(),
                order.getStatus().isReturnable() && returnRequest == null,
                payable,
                order.getCancellationReason(),
                order.getCancelledAt(),
                order.getDeliveredAt(),
                order.getCreatedAt()
        );
    }

    public InvoiceDto toInvoiceDto(Order order, Payment payment) {
        ShippingAddressSnapshotDto addressDto = new ShippingAddressSnapshotDto(
                order.getShippingFullName(),
                order.getShippingPhone(),
                order.getShippingAddressLine1(),
                order.getShippingAddressLine2(),
                order.getShippingLandmark(),
                order.getShippingCity(),
                order.getShippingState(),
                order.getShippingPostalCode(),
                order.getShippingCountry(),
                order.getShippingAddressType()
        );
        return new InvoiceDto(
                "INV-" + order.getOrderReference(),
                order.getOrderReference(),
                order.getCreatedAt(),
                order.getUser().getFullName(),
                order.getUser().getEmail(),
                addressDto,
                order.getPaymentMethod(),
                payment != null ? payment.getStatus().name() : PaymentStatus.PENDING.name(),
                payment != null ? payment.getTransactionReference() : null,
                order.getItems().stream().map(this::toItemDto).toList(),
                order.getSubtotal(),
                order.getCouponDiscount(),
                order.getShippingFee(),
                order.getTaxRatePercent() != null ? order.getTaxRatePercent() : GST_RATE_PERCENT,
                order.getTaxAmount(),
                order.getGrandTotal()
        );
    }

    public OrderItemDto toItemDto(OrderItem item) {
        return new OrderItemDto(
                item.getId(),
                item.getProduct().getId(),
                item.getSku(),
                item.getProductName(),
                item.getProductSlug(),
                item.getBrandName(),
                item.getVariantLabel(),
                item.getPrimaryImageUrl(),
                item.getUnitPrice(),
                item.getOriginalUnitPrice(),
                item.getQuantity(),
                item.getLineTotal()
        );
    }

    private List<TrackingStepDto> buildTimeline(
            Order order,
            Shipment shipment,
            ReturnRequest returnRequest,
            List<Refund> refunds
    ) {
        OrderStatus status = order.getStatus();
        List<TrackingStepDto> steps = new ArrayList<>();

        if (status == OrderStatus.CANCELLED || (status == OrderStatus.REFUNDED && order.getCancelledAt() != null)) {
            steps.add(new TrackingStepDto("PLACED", "Order Placed", "Order received by SHOPZY", true, false, order.getCreatedAt()));
            steps.add(new TrackingStepDto(
                    "CANCELLED",
                    "Order Cancelled",
                    order.getCancellationReason() != null ? order.getCancellationReason() : "Cancelled before dispatch",
                    true,
                    status == OrderStatus.CANCELLED,
                    order.getCancelledAt()
            ));
            if (status == OrderStatus.REFUNDED) {
                Instant refundAt = refunds.isEmpty() ? order.getUpdatedAt() : refunds.get(0).getProcessedAt();
                steps.add(new TrackingStepDto("REFUNDED", "Refund Processed", "Refund credited back to payment source", true, true, refundAt));
            }
            return steps;
        }

        int stageIndex = switch (status) {
            case PENDING -> 0;
            case CONFIRMED -> 1;
            case PROCESSING -> 2;
            case SHIPPED -> 3;
            case OUT_FOR_DELIVERY -> 4;
            case DELIVERED, RETURN_REQUESTED, RETURNED, REFUNDED -> 5;
            case CANCELLED -> 0;
        };

        steps.add(new TrackingStepDto(
                "CONFIRMED",
                status == OrderStatus.PENDING ? "Awaiting Payment Confirmation" : "Order Confirmed",
                status == OrderStatus.PENDING ? "Complete payment to confirm order" : "Order verified & inventory reserved",
                stageIndex >= 1,
                stageIndex <= 1,
                order.getCreatedAt()
        ));
        steps.add(new TrackingStepDto(
                "PROCESSING",
                "Packed & Processing",
                "Items packed at SHOPZY fulfillment center",
                stageIndex >= 2,
                stageIndex == 2,
                null
        ));
        steps.add(new TrackingStepDto(
                "SHIPPED",
                "Shipped",
                shipment != null ? "Dispatched via " + shipment.getCarrierName() + " (" + shipment.getTrackingNumber() + ")" : "Dispatched",
                stageIndex >= 3,
                stageIndex == 3,
                shipment != null ? shipment.getShippedAt() : null
        ));
        steps.add(new TrackingStepDto(
                "OUT_FOR_DELIVERY",
                "Out for Delivery",
                "Courier partner is on the way",
                stageIndex >= 4,
                stageIndex == 4,
                shipment != null ? shipment.getOutForDeliveryAt() : null
        ));
        steps.add(new TrackingStepDto(
                "DELIVERED",
                "Delivered",
                "Delivered to shipping address",
                stageIndex >= 5,
                status == OrderStatus.DELIVERED,
                order.getDeliveredAt()
        ));

        if (returnRequest != null) {
            steps.add(new TrackingStepDto(
                    "RETURN_REQUESTED",
                    "Return Requested",
                    "Reason: " + returnRequest.getReason(),
                    true,
                    status == OrderStatus.RETURN_REQUESTED,
                    returnRequest.getRequestedAt()
            ));
            if (status == OrderStatus.RETURNED || status == OrderStatus.REFUNDED) {
                steps.add(new TrackingStepDto(
                        "RETURNED",
                        "Item Returned",
                        "Return received and verified",
                        true,
                        status == OrderStatus.RETURNED,
                        returnRequest.getResolvedAt()
                ));
            }
            if (status == OrderStatus.REFUNDED) {
                Instant refundAt = refunds.isEmpty() ? order.getUpdatedAt() : refunds.get(0).getProcessedAt();
                steps.add(new TrackingStepDto(
                        "REFUNDED",
                        "Refund Processed",
                        "Refund issued for returned order",
                        true,
                        true,
                        refundAt
                ));
            }
        }

        return steps;
    }
}
