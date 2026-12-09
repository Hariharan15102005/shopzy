-- ==============================================================================
-- SHOPZY Flyway V1: Phase 1 Platform Metadata Initialization
-- Establishes schema version tracking and verifies relational database setup.
-- Domain tables (users, catalog, cart, orders, etc.) are added in Phases 3-7.
-- ==============================================================================

CREATE TABLE IF NOT EXISTS platform_metadata (
    id BIGINT NOT NULL AUTO_INCREMENT,
    component_key VARCHAR(64) NOT NULL,
    component_value VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_platform_metadata_key UNIQUE (component_key)
);

INSERT INTO platform_metadata (component_key, component_value)
VALUES ('schema_phase', 'PHASE_1_SETUP');
