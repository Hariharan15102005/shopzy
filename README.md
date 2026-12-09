# SHOPZY — Everything You Need, All in One Place

A production-conscious, modular monolith e-commerce platform built with **Java 21**, **Spring Boot 3.x**, **MySQL 8**, **React**, **TypeScript**, and **Tailwind CSS**.

> **Current Stage:** Phase 9 — Nginx and OpsPilot AI Integration Readiness *(Completed; awaiting approval for Phase 10)*

---

## Architecture Overview

SHOPZY follows a strict separation between presentation, business logic, and persistence:

- **Frontend (`frontend/`)**: React + TypeScript + Vite + Tailwind CSS + React Router + TanStack Query + Axios + React Hook Form + Zod + Lucide React.
- **Backend (`backend/`)**: Java 21 + Spring Boot 3.4.x Modular Monolith with Spring Web, Spring Data JPA, Spring Security, Spring Validation, Spring Boot Actuator, Micrometer Prometheus, Flyway, and Swagger/OpenAPI.
- **Database (`database/` & `backend/src/main/resources/db/migration/`)**: MySQL 8 with Flyway versioned schema migrations.
- **Monitoring & Gateway Readiness**: Independent compatibility with an external Nginx reverse proxy and OpsPilot AI monitoring via `/actuator/health`, `/actuator/health/readiness`, `/actuator/prometheus`, structured logs, and `X-Correlation-ID` tracing.

---

## Project Structure

```text
SHOPZY/
├── frontend/                   # React + TypeScript + Vite SPA
├── backend/                    # Java 21 + Spring Boot 3.x Modular Monolith
├── database/
│   └── migrations/             # Database bootstrap scripts & SQL documentation
├── docs/                       # Architecture, API, Database & Progress documentation
├── .env.example                # Safe environment variable template
├── .gitignore
└── README.md
```

---

## Prerequisites

- **Java**: JDK 21+ (verified with JDK 22 targeting Java 21)
- **Maven**: 3.9+
- **Node.js**: 20+ and npm 10+
- **MySQL**: 8.0+

---

## Local Setup Instructions

### 1. Configure Environment Variables

Copy `.env.example` to `.env` (and configure the variables in your shell or IDE run configuration):

```bash
cp .env.example .env
```

Update `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` for your local MySQL instance.

### 2. Initialize MySQL 8 Database

Run the bootstrap script as your MySQL admin user:

```bash
mysql -u root -p < database/migrations/00_create_database.sql
```

Flyway will automatically execute schema migrations from `backend/src/main/resources/db/migration/` when the backend starts.

### 3. Run the Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs on `http://localhost:8080` (configurable via `SERVER_PORT`).

Key Phase 1 verification endpoints:
- API Health: `GET http://localhost:8080/api/v1/health`
- Actuator Health: `GET http://localhost:8080/actuator/health`
- Readiness Probe: `GET http://localhost:8080/actuator/health/readiness`
- Prometheus Metrics: `GET http://localhost:8080/actuator/prometheus`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 4. Run the Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on `http://localhost:5173`.

---

## Running Tests

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Tests
```bash
cd frontend
npm test
```

---

## 10-Phase Development Roadmap

1. **Phase 1**: Architecture and Project Setup *(Completed / Current)*
2. **Phase 2**: Frontend Foundation *(Pending Approval)*
3. **Phase 3**: Product Catalogue and Search
4. **Phase 4**: Authentication and Customer Accounts
5. **Phase 5**: Shopping Features (Cart, Wishlist, Coupons, Inventory)
6. **Phase 6**: Checkout, Payments and Orders
7. **Phase 7**: Admin Dashboard
8. **Phase 8**: Security, Testing and Quality Assurance
9. **Phase 9**: Nginx and OpsPilot AI Integration Readiness
10. **Phase 10**: Deployment Preparation and Final Verification
