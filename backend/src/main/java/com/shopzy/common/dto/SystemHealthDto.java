package com.shopzy.common.dto;

import java.time.Instant;

/**
 * Non-sensitive runtime and database health summary exposed by /api/v1/health.
 */
public record SystemHealthDto(
        String status,
        String application,
        String tagline,
        String environment,
        String databaseStatus,
        String databaseProduct,
        String version,
        Instant timestamp
) {
}
