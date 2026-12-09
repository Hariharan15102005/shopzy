-- ==============================================================================
-- SHOPZY Flyway V10: Seed Store Settings, Promotions, Sample Reviews & Audit Log
-- ==============================================================================

INSERT INTO store_settings (setting_key, setting_value, category, description) VALUES
('store.name', 'SHOPZY', 'GENERAL', 'Public storefront brand name'),
('store.tagline', 'Everything You Need, All in One Place.', 'GENERAL', 'Storefront tagline'),
('store.support_email', 'support@shopzy.in', 'GENERAL', 'Customer support contact email'),
('shipping.free_threshold_inr', '499.00', 'SHIPPING', 'Minimum order subtotal for free standard delivery'),
('shipping.standard_fee_inr', '49.00', 'SHIPPING', 'Standard shipping fee below free threshold'),
('tax.gst_rate_percent', '18.00', 'TAX', 'Standard GST percentage applied at checkout'),
('inventory.low_stock_threshold', '10', 'GENERAL', 'Default low-stock alert threshold for new products'),
('security.refresh_rotation_enabled', 'true', 'SECURITY', 'Enforce single-use HttpOnly refresh token rotation');

INSERT INTO promotions (name, code, banner_title, description, discount_percent, target_category_id, starts_at, expires_at, active) VALUES
('Mega Electronics Week', 'ELEC_FEST', 'Up to 25% Off Flagship Tech & Audio', 'Seasonal electronics showcase across smartphones, laptops, and ANC headphones.', 25, (SELECT id FROM categories WHERE slug = 'electronics'), '2026-01-01 00:00:00', '2027-12-31 23:59:59', TRUE),
('Fashion Fiesta', 'STYLE_20', '20% Off Contemporary Apparel & Footwear', 'Curated savings on seasonal fashion collections.', 20, (SELECT id FROM categories WHERE slug = 'fashion'), '2026-01-01 00:00:00', '2027-12-31 23:59:59', TRUE),
('Home Refresh Sale', 'HOME_15', '15% Off Kitchen & Living Essentials', 'Upgrade cookware, lighting, and ergonomic furniture.', 15, (SELECT id FROM categories WHERE slug = 'home-kitchen'), '2026-01-01 00:00:00', '2027-12-31 23:59:59', TRUE);

INSERT INTO product_reviews (product_id, user_id, reviewer_name, rating, title, comment, verified_purchase, moderation_status) VALUES
((SELECT id FROM products WHERE slug = 'apple-iphone-15-128gb-black'), NULL, 'Rohan Verma', 5, 'Superb camera and battery life', 'Dynamic Island and 48MP camera perform brilliantly even in low light.', TRUE, 'APPROVED'),
((SELECT id FROM products WHERE slug = 'samsung-galaxy-s24-5g-256gb'), NULL, 'Ananya Iyer', 4, 'Compact flagship powerhouse', 'Bright 120Hz display and crisp photos. Fast delivery from SHOPZY.', TRUE, 'PENDING'),
((SELECT id FROM products WHERE slug = 'sony-wh-1000xm5-wireless-anc-headphones'), NULL, 'Vikram Nair', 5, 'Unmatched noise cancellation', 'Essential for flights and deep focus work.', TRUE, 'PENDING'),
((SELECT id FROM products WHERE slug = 'oneplus-12r-5g-256gb'), NULL, 'Anonymous Guest', 1, 'Spam promo link check', 'Suspicious promotional link posted here.', FALSE, 'REJECTED');

INSERT INTO audit_logs (actor_user_id, actor_email, action, entity_type, entity_id, details) VALUES
(NULL, 'system@shopzy.in', 'SYSTEM_INITIALIZED', 'PLATFORM', 'PHASE_7', 'Initialized store settings, promotions, sample reviews, and audit logging.');
