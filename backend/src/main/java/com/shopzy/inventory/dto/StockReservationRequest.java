package com.shopzy.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record StockReservationRequest(
        @Min(value = 1, message = "Quantity must be at least 1")
        int quantity,

        @Size(max = 40)
        String referenceType,

        @Size(max = 80)
        String referenceId
) {
}
