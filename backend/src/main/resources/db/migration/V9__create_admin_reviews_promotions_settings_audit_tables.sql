-- ==============================================================================
-- SHOPZY Flyway V9: Reviews, Promotions, Store Settings, and Admin Audit Logs
-- Compatible with MySQL 8 and H2 (MODE=MySQL).
-- ==============================================================================

CREATE TABLE IF NOT EXISTS product_reviews (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    user_id BIGINT NULL,
    reviewer_name VARCHAR(120) NOT NULL,
    rating INT NOT NULL,
    title VARCHAR(180) NOT NULL,
    comment VARCHAR(1000) NOT NULL,
    verified_purchase BOOLEAN NOT NULL DEFAULT FALSE,
    moderation_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    moderation_notes VARCHAR(255) NULL,
    moderated_by BIGINT NULL,
    moderated_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_reviews_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_reviews_rating CHECK (rating >= 1 AND rating <= 5)
);

CREATE INDEX idx_reviews_status ON product_reviews (moderation_status);
CREATE INDEX idx_reviews_product ON product_reviews (product_id);

CREATE TABLE IF NOT EXISTS promotions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(140) NOT NULL,
    code VARCHAR(50) NOT NULL,
    banner_title VARCHAR(180) NOT NULL,
    description VARCHAR(500) NULL,
    discount_percent INT NOT NULL,
    target_category_id BIGINT NULL,
    starts_at TIMESTAMP NULL,
    expires_at TIMESTAMP NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_promotions_code UNIQUE (code),
    CONSTRAINT fk_promotions_category FOREIGN KEY (target_category_id) REFERENCES categories (id) ON DELETE SET NULL,
    CONSTRAINT chk_promotions_discount CHECK (discount_percent >= 1 AND discount_percent <= 90)
);

CREATE TABLE IF NOT EXISTS store_settings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    setting_key VARCHAR(80) NOT NULL,
    setting_value VARCHAR(500) NOT NULL,
    category VARCHAR(40) NOT NULL,
    description VARCHAR(255) NULL,
    updated_by BIGINT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_store_settings_key UNIQUE (setting_key)
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    actor_user_id BIGINT NULL,
    actor_email VARCHAR(180) NOT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id VARCHAR(80) NOT NULL,
    details VARCHAR(1000) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

CREATE INDEX idx_audit_logs_created ON audit_logs (created_at);
CREATE INDEX idx_audit_logs_entity ON audit_logs (entity_type, entity_id);
