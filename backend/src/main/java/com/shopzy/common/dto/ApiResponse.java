package com.shopzy.common.dto;

import java.time.Instant;
import org.slf4j.MDC;

/**
 * Standard response envelope for all SHOPZY v1 REST API responses.
 */
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Instant timestamp,
        String correlationId
) {
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(
                true,
                message,
                data,
                Instant.now(),
                MDC.get("correlationId")
        );
    }
}
