# SHOPZY Database Setup Guide

## Engine Requirements
- **MySQL 8.0+**
- Charset: `utf8mb4`
- Collation: `utf8mb4_unicode_ci`

## Initial Setup

1. Ensure the MySQL 8 service (`MYSQL80` on Windows or `mysql` on Linux) is running on port `3306`.
2. Execute `database/migrations/00_create_database.sql` as a privileged user to create the `shopzy` database:
   ```sql
   CREATE DATABASE IF NOT EXISTS shopzy
       CHARACTER SET utf8mb4
       COLLATE utf8mb4_unicode_ci;
   ```
3. Configure `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, and `DB_PASSWORD` via environment variables or local `.env`.

## Flyway Migration Strategy

- Flyway migrations live inside `backend/src/main/resources/db/migration/` (`V1`–`V12`) so they are bundled cleanly in the executable JAR.
- Naming convention: `V{version}__{description}.sql` (e.g., `V1__init_phase1_metadata.sql`).
- Hibernate is configured with `ddl-auto: validate` in `dev` and `prod` profiles to guarantee JPA entities always match Flyway migrations.

## Production MySQL 8 Validation Procedure

1. Provision a dedicated least-privilege database user (never `root` in production):
   ```sql
   CREATE USER 'shopzy_app'@'<APP_HOST_OR_SUBNET>' IDENTIFIED BY '<STRONG_PASSWORD>';
   GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON shopzy.* TO 'shopzy_app'@'<APP_HOST_OR_SUBNET>';
   FLUSH PRIVILEGES;
   ```
2. Verify MySQL 8 TLS & charset (`utf8mb4` / `utf8mb4_unicode_ci`) since `application-prod.yml` requires `useSSL=true&requireSSL=true`.
3. Start the backend with `SPRING_PROFILES_ACTIVE=prod` and verify:
   - `SELECT version, description, success FROM shopzy.flyway_schema_history ORDER BY installed_rank;` shows `1`..`12` with `success = 1`.
   - Hibernate starts cleanly with `ddl-auto: validate` (no schema validation errors).
   - `GET /api/v1/health` returns `databaseProduct: "MySQL"`, `databaseStatus: "UP"`.
   - Restart the backend once and confirm `Flyway` reports schema up to date with no errors.
   - Review seeded sample rows in `V3` (catalog), `V7` (coupons), and `V10` (promotions, sample reviews, default store settings) before opening to public users.
