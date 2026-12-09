package com.shopzy.exception;

import java.time.Instant;
import java.util.Map;

/**
 * Standardized error response payload returned by GlobalExceptionHandler.
 */
public record ApiErrorResponse(
        boolean success,
        int status,
        String error,
        String message,
        String path,
        Instant timestamp,
        String correlationId,
        Map<String, String> fieldErrors
) {
}
