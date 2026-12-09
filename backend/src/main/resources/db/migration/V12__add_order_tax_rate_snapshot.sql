-- ==============================================================================
-- SHOPZY Flyway V12: Order Tax Rate Snapshot
-- Ensures historical orders and invoices keep the GST rate active at purchase time
-- even when store_settings.tax.gst_rate_percent is updated later.
-- Compatible with MySQL 8 and H2 (MODE=MySQL).
-- ==============================================================================

ALTER TABLE orders ADD COLUMN tax_rate_percent DECIMAL(5, 2) NOT NULL DEFAULT 18.00;
