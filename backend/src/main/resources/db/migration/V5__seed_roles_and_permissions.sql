-- ==============================================================================
-- SHOPZY Flyway V5: Seed RBAC Roles & Permissions
-- ==============================================================================

INSERT INTO roles (name, description) VALUES
('ROLE_CUSTOMER', 'Standard authenticated SHOPZY customer'),
('ROLE_ADMIN', 'Platform administrator with full store management privileges');

INSERT INTO permissions (name, description) VALUES
('PROFILE_READ', 'Read own customer profile and addresses'),
('PROFILE_WRITE', 'Update own customer profile and addresses'),
('ORDER_CREATE', 'Place and manage own customer orders'),
('ADMIN_CATALOG_MANAGE', 'Manage products, categories, brands, and inventory'),
('ADMIN_ORDER_MANAGE', 'Manage customer orders, returns, and refunds'),
('ADMIN_USER_MANAGE', 'View and manage customer accounts and roles');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'ROLE_CUSTOMER'
  AND p.name IN ('PROFILE_READ', 'PROFILE_WRITE', 'ORDER_CREATE');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'ROLE_ADMIN';
