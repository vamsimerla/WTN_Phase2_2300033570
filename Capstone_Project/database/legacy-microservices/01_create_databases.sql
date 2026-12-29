-- ============================================================================
-- NovaCart E-Commerce Platform - Database Creation Script (MySQL 8.0+)
-- Student: Vamsi Merla | WTN Java Full Stack Phase 2 Capstone
-- Run this FIRST in MySQL Workbench (or mysql CLI) as a privileged user.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS novacart_auth
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS novacart_user
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS novacart_product
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS novacart_inventory
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS novacart_cart
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS novacart_order
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS novacart_payment
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS novacart_delivery
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS novacart_notification
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Optional dedicated least-privilege application user (replace password locally):
-- CREATE USER IF NOT EXISTS 'novacart_app'@'localhost' IDENTIFIED BY 'CHANGE_ME_LOCAL_ONLY';
-- GRANT ALL PRIVILEGES ON novacart_auth.* TO 'novacart_app'@'localhost';
-- GRANT ALL PRIVILEGES ON novacart_user.* TO 'novacart_app'@'localhost';
-- GRANT ALL PRIVILEGES ON novacart_product.* TO 'novacart_app'@'localhost';
-- GRANT ALL PRIVILEGES ON novacart_inventory.* TO 'novacart_app'@'localhost';
-- GRANT ALL PRIVILEGES ON novacart_cart.* TO 'novacart_app'@'localhost';
-- GRANT ALL PRIVILEGES ON novacart_order.* TO 'novacart_app'@'localhost';
-- GRANT ALL PRIVILEGES ON novacart_payment.* TO 'novacart_app'@'localhost';
-- GRANT ALL PRIVILEGES ON novacart_delivery.* TO 'novacart_app'@'localhost';
-- GRANT ALL PRIVILEGES ON novacart_notification.* TO 'novacart_app'@'localhost';
-- FLUSH PRIVILEGES;

SHOW DATABASES LIKE 'novacart_%';
