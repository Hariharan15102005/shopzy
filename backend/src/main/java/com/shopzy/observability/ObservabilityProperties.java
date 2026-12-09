package com.shopzy.observability;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Controls private-network access to Prometheus metrics endpoint.
 */
@ConfigurationProperties(prefix = "app.observability")
public record ObservabilityProperties(
        String prometheusAllowedIps
) {
}
