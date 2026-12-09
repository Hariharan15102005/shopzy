package com.shopzy.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * Custom Micrometer application metrics exposed on /actuator/prometheus
 * for external monitoring platforms such as Prometheus and OpsPilot AI.
 */
@Component
public class ShopzyMetrics {

    public static final String APPLICATION_ERRORS_METRIC = "shopzy.application.errors.total";
    public static final String HTTP_STATUS_FAMILY_METRIC = "shopzy.http.responses.total";

    private final MeterRegistry meterRegistry;

    public ShopzyMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        // Pre-register baseline counters so series exist immediately at startup for Prometheus scrapes
        Counter.builder(APPLICATION_ERRORS_METRIC)
                .description("Total application and HTTP errors recorded by SHOPZY")
                .tags("category", "internal", "exception", "none", "status", "500")
                .register(meterRegistry);
    }

    public void recordApplicationError(String category, String exceptionName, int status) {
        Counter.builder(APPLICATION_ERRORS_METRIC)
                .description("Total application and HTTP errors recorded by SHOPZY")
                .tags(
                        "category", safeTag(category),
                        "exception", safeTag(exceptionName),
                        "status", String.valueOf(status)
                )
                .register(meterRegistry)
                .increment();
    }

    public void recordHttpResponse(String method, int status) {
        String family = (status / 100) + "xx";
        Counter.builder(HTTP_STATUS_FAMILY_METRIC)
                .description("Total HTTP responses grouped by method and status family")
                .tags("method", safeTag(method), "status_family", family, "status", String.valueOf(status))
                .register(meterRegistry)
                .increment();
    }

    private String safeTag(String value) {
        return (value == null || value.isBlank()) ? "unknown" : value;
    }
}
