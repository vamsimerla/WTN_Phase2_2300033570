-- ============================================================================
-- NovaCart E-Commerce Platform - Verification Queries
-- Run in MySQL Workbench to verify row counts across all microservices.
-- ============================================================================

SELECT 'auth_users'       AS table_name, COUNT(*) AS row_count FROM novacart_auth.auth_users
UNION ALL SELECT 'user_profiles',      COUNT(*) FROM novacart_user.user_profiles
UNION ALL SELECT 'addresses',          COUNT(*) FROM novacart_user.addresses
UNION ALL SELECT 'wishlist_items',     COUNT(*) FROM novacart_user.wishlist_items
UNION ALL SELECT 'categories',         COUNT(*) FROM novacart_product.categories
UNION ALL SELECT 'products',           COUNT(*) FROM novacart_product.products
UNION ALL SELECT 'product_reviews',    COUNT(*) FROM novacart_product.product_reviews
UNION ALL SELECT 'inventory_items',    COUNT(*) FROM novacart_inventory.inventory_items
UNION ALL SELECT 'orders',             COUNT(*) FROM novacart_order.orders
UNION ALL SELECT 'order_items',        COUNT(*) FROM novacart_order.order_items
UNION ALL SELECT 'payments',           COUNT(*) FROM novacart_payment.payments
UNION ALL SELECT 'shipments',          COUNT(*) FROM novacart_delivery.shipments
UNION ALL SELECT 'tracking_events',    COUNT(*) FROM novacart_delivery.tracking_events
UNION ALL SELECT 'notifications',      COUNT(*) FROM novacart_notification.notifications;
