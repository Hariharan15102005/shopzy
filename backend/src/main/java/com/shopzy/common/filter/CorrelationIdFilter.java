package com.shopzy.common.filter;

import com.shopzy.observability.ShopzyMetrics;
import com.shopzy.security.AuthRateLimitProperties;
import com.shopzy.security.TrustedProxyIpResolver;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Assigns or propagates X-Correlation-ID and X-Request-ID across HTTP requests,
 * captures forwarded client IP context behind reverse proxies (Nginx),
 * populates SLF4J MDC, emits structured privacy-safe HTTP access logs,
 * and records HTTP response family metrics for OpsPilot / Prometheus monitoring.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);

    public static final String CORRELATION_HEADER = "X-Correlation-ID";
    public static final String REQUEST_ID_HEADER = "X-Request-ID";
    public static final String CORRELATION_MDC_KEY = "correlationId";
    public static final String REQUEST_ID_MDC_KEY = "requestId";
    public static final String CLIENT_IP_MDC_KEY = "clientIp";

    private final ShopzyMetrics shopzyMetrics;
    private final TrustedProxyIpResolver ipResolver;

    public CorrelationIdFilter() {
        this(null, null);
    }

    public CorrelationIdFilter(@Nullable ShopzyMetrics shopzyMetrics) {
        this(shopzyMetrics, null);
    }

    @Autowired
    public CorrelationIdFilter(
            @Nullable ShopzyMetrics shopzyMetrics,
            @Nullable AuthRateLimitProperties rateLimitProperties
    ) {
        this.shopzyMetrics = shopzyMetrics;
        String trusted = rateLimitProperties != null && rateLimitProperties.trustedProxies() != null
                ? rateLimitProperties.trustedProxies()
                : "127.0.0.1,::1,0:0:0:0:0:0:0:1";
        this.ipResolver = new TrustedProxyIpResolver(trusted);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String correlationId = resolveHeaderOrUuid(request.getHeader(CORRELATION_HEADER));
        String requestId = resolveHeaderOrUuid(request.getHeader(REQUEST_ID_HEADER));
        String clientIp = resolveClientIp(request);

        MDC.put(CORRELATION_MDC_KEY, correlationId);
        MDC.put(REQUEST_ID_MDC_KEY, requestId);
        MDC.put(CLIENT_IP_MDC_KEY, clientIp);

        response.setHeader(CORRELATION_HEADER, correlationId);
        response.setHeader(REQUEST_ID_HEADER, requestId);

        long startNanos = System.nanoTime();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = Math.max(0L, (System.nanoTime() - startNanos) / 1_000_000L);
            int status = response.getStatus();
            String uri = request.getRequestURI();

            if (shopzyMetrics != null) {
                shopzyMetrics.recordHttpResponse(request.getMethod(), status);
            }

            // Structured request log without query strings, tokens, passwords, or customer PII
            if (!"/actuator/prometheus".equals(uri)) {
                if (status >= 500) {
                    log.error("event=http_request method={} path={} status={} durationMs={} clientIp={} corrId={} reqId={}",
                            request.getMethod(), uri, status, durationMs, clientIp, correlationId, requestId);
                } else if (status >= 400) {
                    log.warn("event=http_request method={} path={} status={} durationMs={} clientIp={} corrId={} reqId={}",
                            request.getMethod(), uri, status, durationMs, clientIp, correlationId, requestId);
                } else {
                    log.info("event=http_request method={} path={} status={} durationMs={} clientIp={} corrId={} reqId={}",
                            request.getMethod(), uri, status, durationMs, clientIp, correlationId, requestId);
                }
            }

            MDC.remove(CORRELATION_MDC_KEY);
            MDC.remove(REQUEST_ID_MDC_KEY);
            MDC.remove(CLIENT_IP_MDC_KEY);
        }
    }

    private String resolveHeaderOrUuid(String incoming) {
        if (incoming != null && !incoming.isBlank() && incoming.length() <= 64) {
            return incoming.trim();
        }
        return UUID.randomUUID().toString();
    }

    private String resolveClientIp(HttpServletRequest request) {
        return ipResolver.resolveClientIp(request);
    }
}
