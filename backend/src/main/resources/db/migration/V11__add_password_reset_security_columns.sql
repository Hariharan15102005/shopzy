-- ==============================================================================
-- SHOPZY Flyway V11: Password Reset Failed-Attempt Tracking
-- Compatible with MySQL 8 and H2 (MODE=MySQL).
-- ==============================================================================

ALTER TABLE password_reset_tokens ADD COLUMN failed_attempts INT NOT NULL DEFAULT 0;
ALTER TABLE password_reset_tokens ADD COLUMN max_attempts INT NOT NULL DEFAULT 5;
