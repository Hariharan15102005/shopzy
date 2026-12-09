package com.shopzy.inventory.dto;

import java.time.Instant;

public record InventoryTransactionDto(
        Long id,
        Long productId,
        String transactionType,
        int quantityDelta,
        int availableBefore,
        int availableAfter,
        int reservedBefore,
        int reservedAfter,
        String referenceType,
        String referenceId,
        String notes,
        Long actorUserId,
        Instant createdAt
) {
}
