package com.shopzy.inventory.entity;

public enum InventoryTransactionType {
    INITIAL_SEED,
    ADJUSTMENT_ADD,
    ADJUSTMENT_DEDUCT,
    RESERVE,
    RELEASE,
    COMMIT_SALE
}
