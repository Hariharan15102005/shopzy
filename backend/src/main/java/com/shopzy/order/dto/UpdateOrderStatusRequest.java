package com.shopzy.order.dto;

import com.shopzy.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateOrderStatusRequest(
        @NotNull(message = "Next order status is required")
        OrderStatus nextStatus,

        @Size(max = 255)
        String trackingNotes
) {
}
