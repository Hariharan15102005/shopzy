# SHOPZY — Nginx Reverse Proxy & OpsPilot AI Integration Guide

SHOPZY is designed as an independent, self-contained e-commerce modular monolith (`shopzy-backend` + `shopzy-frontend`) that operates behind an external **Nginx** reverse proxy gateway and exposes standardized observability telemetry for **OpsPilot AI** without embedding or merging OpsPilot source code.

---

## 1. Architecture Overview

```
Browser / Mobile Client
        │
        │  HTTPS / HTTP (:80 / :443) + X-Correlation-ID
        ▼
┌─────────────────────────────────────────┐
│          Nginx Reverse Proxy            │
│  - SPA routing (/)                      │
│  - API proxying (/api/**)               │
│  - Auth & API rate limiting             │
│  - Structured JSON access & error logs  │
└───────┬─────────────────────────┬───────┘
        │                         │
        ▼                         ▼
shopzy-frontend (:5173)    shopzy-backend (:8080)
(React + Vite SPA)         - Forwarded header support
                           - Correlation & Request IDs
                           - /actuator/health(/readiness)
                           - /actuator/prometheus
                                  ▲
                                  │ Read-only pull (metrics + logs)
                           OpsPilot AI / Prometheus
```

---

## 2. Nginx Reverse Proxy Configuration

Reference configurations are stored under:
- [nginx.conf](file:///c:/Users/Hariharan%20K/OneDrive/Desktop/Marto/infrastructure/nginx/nginx.conf)
- [shopzy.conf](file:///c:/Users/Hariharan%20K/OneDrive/Desktop/Marto/infrastructure/nginx/shopzy.conf) (local dev proxy)
- [shopzy.prod.conf](file:///c:/Users/Hariharan%20K/OneDrive/Desktop/Marto/infrastructure/nginx/shopzy.prod.conf) (production same-origin HTTPS template)

### Frontend Routing
- Requests to `/` route to the frontend SPA (`upstream shopzy_frontend` during Vite dev, or static `dist/` assets with `try_files $uri $uri/ /index.html;` in production).
- Set `VITE_API_BASE_URL=/api/v1` when serving frontend and backend under the same Nginx origin so browser requests, `HttpOnly` refresh cookies (`Path=/api/v1/auth`), and `X-Correlation-ID` headers flow on one origin.

### Backend API Proxying & Forwarded Headers
All `/api/` traffic proxies to `http://shopzy_backend` with:
- `Host $http_host`
- `X-Real-IP $remote_addr`
- `X-Forwarded-For $proxy_add_x_forwarded_for`
- `X-Forwarded-Proto $scheme`
- `X-Forwarded-Host $http_host`
- `X-Forwarded-Port $server_port`
- `X-Request-ID $request_id`
- `X-Correlation-ID $shopzy_correlation_id`

Backend support in [application.yml](file:///c:/Users/Hariharan%20K/OneDrive/Desktop/Marto/backend/src/main/resources/application.yml):
- `server.port: ${SERVER_PORT:8080}`
- `server.shutdown: graceful` (`spring.lifecycle.timeout-per-shutdown-phase: 30s`)
- `server.forward-headers-strategy: native`

---

## 3. Nginx Access Logs, Error Logs & Backend Structured Tracing

### Nginx Access Logs (`shopzy_json`)
`nginx.conf` writes structured single-line JSON entries to `/var/log/nginx/shopzy.access.log`:
- `timestamp`, `service`, `remote_addr`, `x_forwarded_for`, `method`, `uri`, `status`, `bytes_sent`, `request_time`, `upstream_response_time`, `upstream_status`, `correlation_id`, `request_id`, `user_agent`.
- Note `$uri` (without `$args`) avoids writing query strings to logs.

### Nginx Error Logs
`shopzy.conf` records upstream timeouts, connection resets, and gateway errors at `warn` level in `/var/log/nginx/shopzy.error.log`.

### Backend Structured Application Logs
- Implemented by [CorrelationIdFilter.java](file:///c:/Users/Hariharan%20K/OneDrive/Desktop/Marto/backend/src/main/java/com/shopzy/common/filter/CorrelationIdFilter.java) and `logging.pattern.console` in [application.yml](file:///c:/Users/Hariharan%20K/OneDrive/Desktop/Marto/backend/src/main/resources/application.yml):
  - MDC keys: `correlationId` (`X-Correlation-ID`), `requestId` (`X-Request-ID`), `clientIp` (forwarded client IP).
  - Echoes both `X-Correlation-ID` and `X-Request-ID` in response headers.
  - Emits `event=http_request method=... path=... status=... durationMs=... clientIp=... corrId=... reqId=...`.
  - **Privacy invariant:** Never logs Authorization headers, JWT tokens, cookies, passwords, query params, or customer PII.

---

## 4. Rate Limiting

Configured in `nginx.conf` and `shopzy.conf`:
- `shopzy_auth_limit` (`5r/s` per client IP, `burst=10 nodelay`) protecting `/api/v1/auth/*` against credential stuffing and brute-force attempts.
- `shopzy_api_limit` (`30r/s` per client IP, `burst=60 nodelay`) protecting general `/api/*` traffic.
- Excess traffic receives HTTP `429 Too Many Requests`.

---

## 5. Health Checks & Prometheus Metrics

### Health & Readiness Endpoints
- `GET /nginx-health`: Gateway-level liveness check (`200 OK`).
- `GET /api/v1/health`: Application & SQL `SELECT 1` DB check with correlation ID.
- `GET /actuator/health`: Spring Boot Actuator aggregate health.
- `GET /actuator/health/readiness` & `/actuator/health/liveness`: Kubernetes / load-balancer readiness and liveness probes (`management.endpoint.health.probes.enabled=true`).
- Detailed component breakdowns remain hidden (`show-details: when_authorized`) unless authenticated with `ROLE_ADMIN`. Sensitive actuator endpoints (`/actuator/metrics`, `/actuator/env`, `/actuator/beans`, etc.) require `ROLE_ADMIN`.

### Prometheus Metrics (`GET /actuator/prometheus`)
Exposed for Prometheus / OpsPilot scraping:
- **JVM metrics:** `jvm_memory_used_bytes`, `jvm_gc_pause_seconds_*`, `jvm_threads_live_threads`, `process_cpu_usage`.
- **HTTP request duration & counts:** `http_server_requests_seconds_count`, `http_server_requests_seconds_sum`, and histogram buckets `http_server_requests_seconds_bucket` (with `0.5`, `0.95`, `0.99` percentiles enabled) tagged by `application="shopzy-backend"`, `method`, `uri`, `status`, `outcome`.
- **Application response & error metrics:** `shopzy_http_responses_total` (`method`, `status_family`, `status`) and `shopzy_application_errors_total` (`category`, `exception`, `status`) implemented in [ShopzyMetrics.java](file:///c:/Users/Hariharan%20K/OneDrive/Desktop/Marto/backend/src/main/java/com/shopzy/observability/ShopzyMetrics.java).

---

## 6. OpsPilot AI Monitoring Requirements

OpsPilot AI operates **strictly outside** the SHOPZY repository and consumes read-only telemetry:
1. **Metrics Scrape Target:** Poll `http://<nginx-host>/actuator/prometheus` every `15s` (restrict external access via Nginx internal subnet allowlists in production).
2. **Health & Readiness Checks:** Probe `/actuator/health/readiness` and `/nginx-health` to detect database loss or rolling-restart drain states.
3. **Log Ingestion & Correlation:** Collect Nginx `shopzy.access.log` (JSON), Nginx `shopzy.error.log`, and backend console logs, joining upstream gateway latency (`upstream_response_time`) to backend logs via `correlation_id` (`X-Correlation-ID`) and `request_id` (`X-Request-ID`).
4. **Alert Signals for OpsPilot AI:**
   - Error-rate spikes via `rate(shopzy_application_errors_total[5m])` or HTTP `5xx` rate on `http_server_requests_seconds_count`.
   - Latency degradation via p95/p99 calculated from `http_server_requests_seconds_bucket`.
   - Gateway rate-limit (`status=429`) or DB readiness (`readiness != UP`) transitions.
