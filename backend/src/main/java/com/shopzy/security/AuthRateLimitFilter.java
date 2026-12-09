package com.shopzy.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.exception.ApiErrorResponse;
import com.shopzy.observability.ShopzyMetrics;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lightweight, bounded in-memory fixed-window rate limiter for authentication endpoints.
 * Complements Nginx gateway rate limiting for defense in depth on single-instance deployments.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(AuthRateLimitFilter.class);

    private static final Map<String, String> PROTECTED_AUTH_PATHS = Map.of(
            "/api/v1/auth/login", "login",
            "/api/v1/auth/register", "register",
            "/api/v1/auth/forgot-password", "forgot-password",
            "/api/v1/auth/reset-password", "reset-password",
            "/api/v1/auth/refresh", "refresh"
    );

    private final AuthRateLimitProperties properties;
    private final ObjectMapper objectMapper;
    private final ShopzyMetrics shopzyMetrics;
    private final TrustedProxyIpResolver ipResolver;
    private final ConcurrentHashMap<String, WindowBucket> buckets = new ConcurrentHashMap<>();
    private final AtomicLong requestCounter = new AtomicLong(0L);

    @Autowired
    public AuthRateLimitFilter(
            AuthRateLimitProperties properties,
            ObjectMapper objectMapper,
            @Nullable ShopzyMetrics shopzyMetrics
    ) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.shopzyMetrics = shopzyMetrics;
        this.ipResolver = new TrustedProxyIpResolver(properties.trustedProxies());
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!properties.enabled()) {
            return true;
        }
        if (!HttpMethod.POST.matches(request.getMethod())) {
            return true;
        }
        return !PROTECTED_AUTH_PATHS.containsKey(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String uri = request.getRequestURI();
        int maxRequests = resolveLimit(uri);
        if (maxRequests <= 0) {
            filterChain.doFilter(request, response);
            return;
        }

        long windowMillis = Math.max(1L, properties.windowSeconds()) * 1000L;
        long now = System.currentTimeMillis();
        String clientIp = resolveTrustedClientIp(request);
        String bucketKey = uri + "|" + clientIp;

        if (requestCounter.incrementAndGet() % 256 == 0 || buckets.size() >= Math.max(100, properties.maxTrackedKeys())) {
            evictExpiredOrExcess(now, windowMillis);
        }

        WindowBucket bucket = buckets.compute(bucketKey, (k, existing) -> {
            if (existing == null || now - existing.windowStartMillis() >= windowMillis) {
                return new WindowBucket(now, new AtomicInteger(1));
            }
            existing.count().incrementAndGet();
            return existing;
        });

        int currentCount = bucket.count().get();
        if (currentCount > maxRequests) {
            long retryAfterSeconds = Math.max(1L, ((bucket.windowStartMillis() + windowMillis) - now + 999L) / 1000L);
            if (shopzyMetrics != null) {
                shopzyMetrics.recordApplicationError("rate_limit", "RateLimitExceeded", HttpStatus.TOO_MANY_REQUESTS.value());
            }
            log.warn("event=auth_rate_limited path={} clientIp={} count={} limit={}",
                    uri, clientIp, currentCount, maxRequests);

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfterSeconds));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            ApiErrorResponse body = new ApiErrorResponse(
                    false,
                    HttpStatus.TOO_MANY_REQUESTS.value(),
                    HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
                    "Too many authentication requests. Please wait " + retryAfterSeconds + " seconds before trying again.",
                    uri,
                    Instant.now(),
                    MDC.get("correlationId"),
                    null
            );
            objectMapper.writeValue(response.getOutputStream(), body);
            return;
        }

        filterChain.doFilter(request, response);
    }

    String resolveTrustedClientIp(HttpServletRequest request) {
        return ipResolver.resolveClientIp(request);
    }

    private int resolveLimit(String uri) {
        return switch (uri) {
            case "/api/v1/auth/login" -> properties.loginMaxRequests();
            case "/api/v1/auth/register" -> properties.registerMaxRequests();
            case "/api/v1/auth/forgot-password" -> properties.forgotPasswordMaxRequests();
            case "/api/v1/auth/reset-password" -> properties.resetPasswordMaxRequests();
            case "/api/v1/auth/refresh" -> properties.refreshMaxRequests();
            default -> 0;
        };
    }

    private void evictExpiredOrExcess(long now, long windowMillis) {
        buckets.entrySet().removeIf(entry -> now - entry.getValue().windowStartMillis() >= windowMillis);
        int cap = Math.max(100, properties.maxTrackedKeys());
        if (buckets.size() > cap) {
            int toRemove = buckets.size() - cap;
            var it = buckets.keySet().iterator();
            while (it.hasNext() && toRemove > 0) {
                it.next();
                it.remove();
                toRemove--;
            }
        }
    }

    private record WindowBucket(long windowStartMillis, AtomicInteger count) {
    }
}
