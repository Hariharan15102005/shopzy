# SHOPZY API Documentation

Base URL (Development): `http://localhost:8080/api/v1`  
Interactive Swagger UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI Spec JSON: `http://localhost:8080/v3/api-docs`

---

## Response Envelope

All `/api/v1/...` endpoints return `ApiResponse<T>`:

```json
{
  "success": true,
  "message": "Products retrieved",
  "data": {},
  "timestamp": "2026-12-08T07:00:00Z",
  "correlationId": "a1b2c3d4-..."
}
```

---

## Phase 1 Endpoints
- `GET /api/v1/health` — Backend and live SQL connectivity check
- `GET /actuator/health`, `/actuator/health/readiness`, `/actuator/prometheus`

---

## Phase 3 Product Catalogue & Search Endpoints

### `GET /api/v1/categories`
- Returns the 8 main categories with nested subcategories and active product counts.

### `GET /api/v1/categories/{slug}`
- Returns a single category or subcategory with product counts.

### `GET /api/v1/brands`
- Optional query param: `category` (category slug). Returns active brands with product counts.

### `GET /api/v1/products`
- Supports backend search, filtering, sorting, and pagination (`PagedResponse<ProductSummaryDto>`):
  - `q` — search across product name, brand, category, SKU, description
  - `category` — category or subcategory slug
  - `brand` — brand slug or name (comma-separated supported)
  - `minPrice`, `maxPrice` — INR `BigDecimal` bounds
  - `minRating` — minimum rating (`BigDecimal`)
  - `inStock` — boolean (`stockQuantity > 0`)
  - `minDiscount` — minimum discount percentage
  - `deal`, `bestSeller`, `trending`, `newArrival`, `featured` — boolean flags
  - `sort` — `featured`, `price_asc`, `price_desc`, `rating`, `newest`, `bestselling`, `discount`
  - `page` (default `0`), `size` (default `12`, max `48`)

### `GET /api/v1/products/{id}` & `GET /api/v1/products/slug/{slug}`
- Returns full `ProductDetailDto` including images gallery, variants, specifications, warranty, and return policy.

### `GET /api/v1/products/{id}/related`
- Optional `limit` (default `4`, max `12`). Returns related products in the same category/department.

### `GET /api/v1/products/suggestions`
- Query params: `q`, optional `category`. Returns top 6 matching `ProductSuggestionDto` items for search autocomplete.

---

## Phase 4 Authentication & Customer Account Endpoints

### `POST /api/v1/auth/register`
- Public. Validates `fullName`, `email`, `phone`, `password`, `confirmPassword`. Hashes password with BCrypt (cost 12), assigns `ROLE_CUSTOMER`, issues short-lived JWT access token (`Bearer`), and sets `HttpOnly`, `SameSite=Lax`, `Path=/api/v1/auth` refresh cookie (`shopzy_refresh_token`, stored as SHA-256 hash).

### `POST /api/v1/auth/login`
- Public. Authenticates email & password, issues JWT access token and rotates/stores a new `HttpOnly` refresh cookie.

### `POST /api/v1/auth/refresh`
- Public (uses `HttpOnly` refresh cookie). Rotates refresh token on every call and revokes the entire active session chain on reuse detection.

### `POST /api/v1/auth/logout` & `POST /api/v1/auth/logout-all`
- `logout`: Public; revokes current refresh cookie and clears `shopzy_refresh_token`.
- `logout-all`: Authenticated; revokes all active refresh sessions for the user and clears `shopzy_refresh_token`.

### `POST /api/v1/auth/forgot-password` & `POST /api/v1/auth/reset-password`
- `forgot-password`: Public; generates a 6-digit verification code stored as SHA-256 hash (`devResetCode` returned only in `dev`/`test` profiles when email delivery is not configured).
- `reset-password`: Public; validates email, 6-digit code, and new password, updates BCrypt hash, and revokes all active refresh sessions.

### `GET /api/v1/users/me`, `PUT /api/v1/users/me`, `PUT /api/v1/users/me/password`
- Authenticated (`PROFILE_READ` / `PROFILE_WRITE`). Read/update customer profile (`fullName`, `phone`) and change password (revoking active refresh sessions).

### `GET /api/v1/addresses`, `POST /api/v1/addresses`, `PUT /api/v1/addresses/{id}`, `PATCH /api/v1/addresses/{id}/default`, `DELETE /api/v1/addresses/{id}`
- Authenticated (`PROFILE_READ` / `PROFILE_WRITE`). Strict customer-owned delivery address book CRUD (`userId` ownership enforced on every operation).

### `GET /api/v1/admin/overview`
- Authenticated (`ROLE_ADMIN` required; returns `403 Forbidden` for `ROLE_CUSTOMER`). Minimal Phase 4 RBAC verification endpoint.

---

## Phase 5 Cart, Wishlist, Coupons & Inventory Endpoints

### `GET /api/v1/cart`, `POST /api/v1/cart/items`, `PUT /api/v1/cart/items/{itemId}`, `PATCH /api/v1/cart/items/{itemId}/increment`, `PATCH /api/v1/cart/items/{itemId}/decrement`, `DELETE /api/v1/cart/items/{itemId}`, `DELETE /api/v1/cart`
- Authenticated. Persistent customer shopping cart with backend-only price calculation (`unitPrice`, `lineTotal`, `mrpTotal`, `productSavings`, `subtotal`, `shippingEstimate`, `grandTotal`), live `Inventory` stock validation, and max 10 units per item.

### `POST /api/v1/cart/coupon`, `DELETE /api/v1/cart/coupon`, `GET /api/v1/coupons/available`
- Authenticated. Validates percentage/fixed discounts, `minPurchaseAmount`, `maxDiscountAmount`, `startsAt`/`expiresAt`, `usageLimitTotal`/`usageLimitPerUser`, `firstOrderOnly`, and `restrictedCategory`.

### `GET /api/v1/wishlist`, `POST /api/v1/wishlist/items`, `DELETE /api/v1/wishlist/items/{productId}`, `POST /api/v1/wishlist/items/{productId}/move-to-cart`
- Authenticated. Persistent wishlist with live stock availability badges and atomic move-to-cart.

### `GET /api/v1/inventory/product/{productId}` & `/api/v1/admin/inventory/**`
- Public live stock availability read (`availableStock`, `inStock`, `lowStock`, `stockStatus`).
- Admin-only (`ROLE_ADMIN`) inventory list (`lowStockOnly`), transaction audit history (`/transactions`), stock adjustment (`/adjust`), reservation (`/reserve`), and release (`/release`) using pessimistic row locking (`SELECT ... FOR UPDATE`) and optimistic `@Version`.

### `GET /api/v1/admin/coupons`, `POST /api/v1/admin/coupons`
- Admin-only (`ROLE_ADMIN`) coupon management.

---

## Phase 6 Checkout, Payments & Orders Endpoints

### `POST /api/v1/checkout/summary` & `POST /api/v1/checkout/orders`
- Authenticated (`ORDER_CREATE`). Computes shipping (`STANDARD`, `EXPRESS`, `SAME_DAY`), 18% GST tax, coupon revalidation, and stock checks.
- `orders` enforces idempotency (`idempotencyKey`), atomically reserves inventory, processes COD or safe sandbox UPI/Card simulations via `PaymentGatewayAdapter` (no real card numbers or CVV collected/stored), creates `Order`, `OrderItem`, `Payment`, and `Shipment` records, records `CouponUsage`, and clears the cart.

### `GET /api/v1/orders`, `GET /api/v1/orders/{orderReference}`
- Authenticated. Paginated order history and full order detail with tracking timeline, payment/shipment/return/refund state, and eligibility flags (`cancellable`, `returnable`, `payable`).

### `POST /api/v1/orders/{orderReference}/complete-payment`, `/cancel`, `/return`
- Authenticated customer actions enforcing valid order state transitions, inventory release on cancellation, automatic refund processing when paid, and 10-day return eligibility on delivered orders.

### `GET /api/v1/orders/{orderReference}/invoice` & `/invoice/download`
- Authenticated. Returns structured `InvoiceDto` or downloadable plain-text tax invoice.

### `PATCH /api/v1/admin/orders/{orderReference}/status`
- Admin-only (`ROLE_ADMIN`). Enforces the `OrderStatus` state machine (`PENDING`, `CONFIRMED`, `PROCESSING`, `SHIPPED`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`, `RETURN_REQUESTED`, `RETURNED`, `REFUNDED`).

---

## Phase 7 Admin Dashboard & Operations Endpoints (`ROLE_ADMIN` Only)

### `GET /api/v1/admin/dashboard`, `/analytics`, `/reports`, `/reports/orders/export`
- Requires `ROLE_ADMIN` (`403 Forbidden` for `ROLE_CUSTOMER`, `401 Unauthorized` for anonymous).
- Returns KPIs (`totalRevenue`, `totalOrders`, `totalCustomers`, `totalProducts`, `pendingOrders`, `lowStockCount`), `revenueSeries`, `categoryPerformance`, `lowStockProducts`, `bestSellingProducts`, `recentOrders`, sales breakdowns, inventory valuation, and downloadable CSV orders export (`text/csv`).

### `/api/v1/admin/products`, `/categories`, `/brands`
- Full admin CRUD (`GET`, `POST`, `PUT`, `PATCH /status`, `DELETE`) with Flyway-synced initial inventory on product creation and automatic audit log recording.

### `/api/v1/admin/orders`, `/customers`, `/reviews`
- `GET /api/v1/admin/orders` & `GET /api/v1/admin/orders/{orderReference}`: Search/filter all orders across customers.
- `GET/PATCH /api/v1/admin/customers` (`/status`, `/roles`): Search customers, enable/lock accounts (with self-lockout protection), and update roles.
- `GET/PATCH /api/v1/admin/reviews/{id}/moderate`: Moderate reviews (`PENDING`, `APPROVED`, `REJECTED`, `HIDDEN`).

### `/api/v1/admin/coupons`, `/promotions`, `/returns`, `/refunds`, `/settings`, `/audit-logs`
- Admin coupon create/edit/toggle, promotional campaign management, return processing (`APPROVED`, `PICKED_UP`, `COMPLETED` with inventory restocking, `REJECTED`), refund issuance, batch `StoreSetting` updates, and searchable `AuditLog` history.
