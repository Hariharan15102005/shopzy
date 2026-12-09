package com.shopzy.payment.entity;

public enum PaymentStatus {
    PENDING,
    AUTHORIZED,
    PAID,
    FAILED,
    REFUND_PENDING,
    REFUNDED,
    CANCELLED
}
