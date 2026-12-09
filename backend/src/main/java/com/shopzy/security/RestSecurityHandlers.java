package com.shopzy.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.exception.ApiErrorResponse;
import com.shopzy.observability.ShopzyMetrics;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.Nullable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Emits consistent ApiErrorResponse JSON payloads for filter-level 401 and 403 responses.
 */
@Component
public class RestSecurityHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;
    private final ShopzyMetrics shopzyMetrics;

    public RestSecurityHandlers(ObjectMapper objectMapper) {
        this(objectMapper, null);
    }

    @Autowired
    public RestSecurityHandlers(ObjectMapper objectMapper, @Nullable ShopzyMetrics shopzyMetrics) {
        this.objectMapper = objectMapper;
        this.shopzyMetrics = shopzyMetrics;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        writeError(response, HttpStatus.UNAUTHORIZED, "Authentication is required to access this resource", request.getRequestURI());
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException {
        writeError(response, HttpStatus.FORBIDDEN, "You do not have permission to access this resource", request.getRequestURI());
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String message, String path) throws IOException {
        if (shopzyMetrics != null) {
            String category = status == HttpStatus.UNAUTHORIZED ? "auth" : "forbidden";
            shopzyMetrics.recordApplicationError(category, status.getReasonPhrase(), status.value());
        }
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiErrorResponse body = new ApiErrorResponse(
                false,
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                Instant.now(),
                MDC.get("correlationId"),
                null
        );
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
