# SHOPZY Architecture

## 1. Modular Monolith Design

SHOPZY is structured as a single deployable Spring Boot modular monolith (`com.shopzy`) with explicit domain package boundaries so modules remain cohesive and maintainable without premature microservice overhead.

### Backend Domain Packages
- `config`: OpenAPI, Jackson, and application configuration.
- `security`: Spring Security filter chain, CORS policy, JWT foundation, BCrypt password encoder.
- `common`: Shared API response wrappers (`ApiResponse<T>`), correlation ID filter, health diagnostics.
- `exception`: Global `@RestControllerAdvice` exception handler and standardized error DTOs.
- Domain modules (implemented progressively in Phases 3–7): `auth`, `user`, `address`, `catalog`, `category`, `brand`, `inventory`, `cart`, `wishlist`, `order`, `payment`, `shipment`, `coupon`, `review`, `notification`, `admin`, `analytics`.

## 2. Frontend-Backend Communication

- The React SPA communicates exclusively over HTTPS/HTTP REST APIs prefixed with `/api/v1/`.
- `frontend/src/services/apiClient.ts` configures a centralized Axios instance using `VITE_API_BASE_URL` (defaulting to `/api/v1` with Vite dev proxy or `http://localhost:8080/api/v1`).
- Every API response follows a uniform envelope:
  ```json
  {
    "success": true,
    "message": "string",
    "data": {},
    "timestamp": "2026-12-08T00:00:00Z",
    "correlationId": "uuid"
  }
  ```
- CORS is strictly driven by `CORS_ALLOWED_ORIGINS` (defaulting to `http://localhost:5173` in `dev`).

## 3. MySQL & Flyway Persistence Strategy

- MySQL 8 (`utf8mb4_unicode_ci`) serves as the single source of truth.
- Spring Data JPA / Hibernate operates with `open-in-view: false` and `ddl-auto: validate` (in `dev` and `prod`) so Flyway owns 100% of DDL schema changes.
- All monetary columns in future phases will use `DECIMAL(12, 2)` mapped to `java.math.BigDecimal`.

## 4. Future Nginx & OpsPilot AI Integration

SHOPZY runs independently of OpsPilot AI and exposes:
- `/actuator/health` and `/actuator/health/readiness`
- `/actuator/prometheus`
- `X-Correlation-ID` propagation in HTTP headers and SLF4J MDC logs
- `server.forward-headers-strategy=framework` and `server.shutdown=graceful`
