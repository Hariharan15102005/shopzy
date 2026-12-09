package com.shopzy.common.controller;

import com.shopzy.common.dto.ApiResponse;
import com.shopzy.common.dto.SystemHealthDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.sql.Connection;
import java.time.Instant;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public system health endpoint verifying Spring Boot and database connectivity.
 */
@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "System Health", description = "Phase 1 platform & database connectivity checks")
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;
    private final Environment environment;
    private final String appVersion;

    public HealthController(
            JdbcTemplate jdbcTemplate,
            DataSource dataSource,
            Environment environment,
            @Value("${app.version:0.1.0-phase1}") String appVersion
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
        this.environment = environment;
        this.appVersion = appVersion;
    }

    @GetMapping
    @Operation(summary = "Check API and database health", description = "Verifies backend runtime and live SQL connectivity")
    public ResponseEntity<ApiResponse<SystemHealthDto>> health() {
        String dbStatus = "DOWN";
        String dbProduct = "Unknown";

        try {
            Integer ping = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            if (ping != null && ping == 1) {
                dbStatus = "UP";
            }
            try (Connection conn = dataSource.getConnection()) {
                dbProduct = conn.getMetaData().getDatabaseProductName();
            }
        } catch (Exception ex) {
            log.error("Database connectivity check failed: {}", ex.getMessage());
        }

        String[] activeProfiles = environment.getActiveProfiles();
        String envLabel = activeProfiles.length > 0 ? String.join(",", activeProfiles) : "default";
        boolean healthy = "UP".equals(dbStatus);

        SystemHealthDto payload = new SystemHealthDto(
                healthy ? "UP" : "DEGRADED",
                "SHOPZY",
                "Everything You Need, All in One Place.",
                envLabel,
                dbStatus,
                dbProduct,
                appVersion,
                Instant.now()
        );

        HttpStatus status = healthy ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        String message = healthy
                ? "SHOPZY backend and database are healthy"
                : "SHOPZY backend is running, but database connectivity check failed";

        return ResponseEntity.status(status).body(ApiResponse.ok(message, payload));
    }
}
