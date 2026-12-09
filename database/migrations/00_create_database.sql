-- ==============================================================================
-- SHOPZY — MySQL 8 Initial Database Bootstrap Script
-- Run this once as a privileged MySQL user (e.g., root) before starting
-- the Spring Boot backend for the first time.
-- ==============================================================================

CREATE DATABASE IF NOT EXISTS shopzy
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Optional dedicated application user (recommended over root):
-- CREATE USER IF NOT EXISTS 'shopzy_user'@'localhost' IDENTIFIED BY 'replace_with_strong_password';
-- GRANT ALL PRIVILEGES ON shopzy.* TO 'shopzy_user'@'localhost';
-- FLUSH PRIVILEGES;
