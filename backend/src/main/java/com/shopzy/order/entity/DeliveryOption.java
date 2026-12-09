package com.shopzy.order.entity;

import java.math.BigDecimal;

public enum DeliveryOption {
    STANDARD("Standard Delivery (3–5 days)", 4, new BigDecimal("49.00"), new BigDecimal("499.00")),
    EXPRESS("Express Delivery (1–2 days)", 2, new BigDecimal("99.00"), null),
    SAME_DAY("Priority Same-Day Delivery", 0, new BigDecimal("149.00"), null);

    private final String label;
    private final int estimatedDays;
    private final BigDecimal fee;
    private final BigDecimal freeThreshold;

    DeliveryOption(String label, int estimatedDays, BigDecimal fee, BigDecimal freeThreshold) {
        this.label = label;
        this.estimatedDays = estimatedDays;
        this.fee = fee;
        this.freeThreshold = freeThreshold;
    }

    public String getLabel() {
        return label;
    }

    public int getEstimatedDays() {
        return estimatedDays;
    }

    public BigDecimal calculateFee(BigDecimal discountedSubtotal) {
        if (discountedSubtotal == null || discountedSubtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        if (freeThreshold != null && discountedSubtotal.compareTo(freeThreshold) >= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return fee;
    }
}
