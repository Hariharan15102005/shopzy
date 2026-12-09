package com.shopzy.inventory.dto;

import java.time.Instant;

public record InventoryDto(
        Long id,
        Long productId,
        String productSku,
        String productName,
        int availableStock,
        int reservedStock,
        int lowStockThreshold,
        boolean inStock,
        boolean lowStock,
        String stockStatus,
        Long version,
        Instant updatedAt
) {
}
