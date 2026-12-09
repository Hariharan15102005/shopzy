-- ==============================================================================
-- SHOPZY Flyway V7: Seed Inventory & Launch Coupons
-- ==============================================================================

INSERT INTO inventories (product_id, available_stock, reserved_stock, low_stock_threshold, version)
SELECT id, stock_quantity, 0, 10, 0
FROM products;

INSERT INTO inventory_transactions (
    inventory_id,
    product_id,
    transaction_type,
    quantity_delta,
    available_before,
    available_after,
    reserved_before,
    reserved_after,
    reference_type,
    reference_id,
    notes
)
SELECT
    i.id,
    i.product_id,
    'INITIAL_SEED',
    i.available_stock,
    0,
    i.available_stock,
    0,
    0,
    'CATALOG_SEED',
    CONCAT('PROD-', i.product_id),
    'Initial stock synchronized from catalog product seed'
FROM inventories i;

INSERT INTO coupons (
    code,
    title,
    description,
    discount_type,
    discount_value,
    min_purchase_amount,
    max_discount_amount,
    starts_at,
    expires_at,
    usage_limit_total,
    usage_limit_per_user,
    used_count,
    first_order_only,
    restricted_category_id,
    active
) VALUES
(
    'WELCOME10',
    '10% Off Your First Order',
    'Get 10% off up to ₹1,500 on your first SHOPZY order of ₹500 or more.',
    'PERCENTAGE',
    10.00,
    500.00,
    1500.00,
    '2026-01-01 00:00:00',
    '2027-12-31 23:59:59',
    1000,
    1,
    0,
    TRUE,
    NULL,
    TRUE
),
(
    'SHOPZY200',
    'Flat ₹200 Off Storewide',
    'Save flat ₹200 on orders of ₹999 or more across all categories.',
    'FIXED',
    200.00,
    999.00,
    200.00,
    '2026-01-01 00:00:00',
    '2027-12-31 23:59:59',
    500,
    3,
    0,
    FALSE,
    NULL,
    TRUE
),
(
    'TECH15',
    '15% Off Electronics',
    'Save 15% up to ₹5,000 on Electronics purchases of ₹2,000 or more.',
    'PERCENTAGE',
    15.00,
    2000.00,
    5000.00,
    '2026-01-01 00:00:00',
    '2027-12-31 23:59:59',
    500,
    2,
    0,
    FALSE,
    (SELECT id FROM categories WHERE slug = 'electronics'),
    TRUE
),
(
    'FASHION250',
    'Flat ₹250 Off Fashion',
    'Save ₹250 on Fashion & Accessories purchases of ₹1,499 or more.',
    'FIXED',
    250.00,
    1499.00,
    250.00,
    '2026-01-01 00:00:00',
    '2027-12-31 23:59:59',
    500,
    2,
    0,
    FALSE,
    (SELECT id FROM categories WHERE slug = 'fashion'),
    TRUE
);
