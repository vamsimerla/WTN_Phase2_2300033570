USE novacart_db;

SELECT 'auth_users'      AS table_name, COUNT(*) AS row_count FROM auth_users
UNION ALL SELECT 'user_profiles',   COUNT(*) FROM user_profiles
UNION ALL SELECT 'addresses',       COUNT(*) FROM addresses
UNION ALL SELECT 'categories',      COUNT(*) FROM categories
UNION ALL SELECT 'products',        COUNT(*) FROM products
UNION ALL SELECT 'product_reviews', COUNT(*) FROM product_reviews
UNION ALL SELECT 'wishlist_items',  COUNT(*) FROM wishlist_items
UNION ALL SELECT 'inventory_items', COUNT(*) FROM inventory_items
UNION ALL SELECT 'orders',          COUNT(*) FROM orders
UNION ALL SELECT 'order_items',     COUNT(*) FROM order_items
UNION ALL SELECT 'payments',        COUNT(*) FROM payments
UNION ALL SELECT 'shipments',       COUNT(*) FROM shipments
UNION ALL SELECT 'tracking_events', COUNT(*) FROM tracking_events
UNION ALL SELECT 'notifications',   COUNT(*) FROM notifications;
