-- ============================================================================
-- NovaCart E-Commerce Platform — Unified Single MySQL Database (MySQL 8.0+)
-- Student: Vamsi Merla | WTN Java Full Stack Phase 2 (Simplified Architecture)
-- Run this single script in MySQL Workbench (or mysql CLI).
-- Safe to re-run (uses IF NOT EXISTS and INSERT IGNORE).
-- ============================================================================

CREATE DATABASE IF NOT EXISTS novacart_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE novacart_db;

-- ----------------------------------------------------------------------------
-- 1. Authentication Users (BCrypt hashes updated by Spring Boot DataSeeder)
--    Demo Accounts:
--      Admin:    admin@novacart.local  / Admin@123    (ROLE_ADMIN)
--      Customer: vamsi@novacart.local  / Customer@123 (ROLE_CUSTOMER)
--      Customer: ananya@novacart.local / Customer@123 (ROLE_CUSTOMER)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS auth_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_CUSTOMER',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_auth_users_email (email),
    INDEX idx_auth_users_role (role)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. User Profiles, Addresses & Wishlist
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    auth_user_id BIGINT NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    phone VARCHAR(30),
    bio VARCHAR(400),
    default_address_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_profile_user FOREIGN KEY (auth_user_id) REFERENCES auth_users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS addresses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    auth_user_id BIGINT NOT NULL,
    label VARCHAR(40) NOT NULL DEFAULT 'Home',
    recipient_name VARCHAR(120) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    line1 VARCHAR(200) NOT NULL,
    line2 VARCHAR(200),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    country VARCHAR(80) NOT NULL DEFAULT 'India',
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_address_user FOREIGN KEY (auth_user_id) REFERENCES auth_users(id) ON DELETE CASCADE,
    INDEX idx_addresses_user (auth_user_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. Categories, Products & Reviews
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(120) NOT NULL UNIQUE,
    description VARCHAR(500),
    image_url VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(180) NOT NULL,
    slug VARCHAR(200) NOT NULL UNIQUE,
    short_description VARCHAR(300),
    description TEXT,
    price DECIMAL(12, 2) NOT NULL,
    compare_at_price DECIMAL(12, 2) NULL,
    image_url VARCHAR(500),
    gallery_urls VARCHAR(1500),
    category_id BIGINT NOT NULL,
    brand VARCHAR(100),
    stock_quantity INT NOT NULL DEFAULT 0,
    rating_avg DECIMAL(3, 2) NOT NULL DEFAULT 0.00,
    review_count INT NOT NULL DEFAULT 0,
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id),
    INDEX idx_products_category (category_id),
    INDEX idx_products_featured (featured),
    INDEX idx_products_price (price)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS product_reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    auth_user_id BIGINT NOT NULL,
    reviewer_name VARCHAR(120) NOT NULL,
    rating INT NOT NULL,
    title VARCHAR(160),
    comment TEXT NOT NULL,
    verified_purchase BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reviews_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_user FOREIGN KEY (auth_user_id) REFERENCES auth_users(id) ON DELETE CASCADE,
    CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5),
    INDEX idx_reviews_product (product_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS wishlist_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    auth_user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_wishlist_user_product (auth_user_id, product_id),
    CONSTRAINT fk_wishlist_user FOREIGN KEY (auth_user_id) REFERENCES auth_users(id) ON DELETE CASCADE,
    CONSTRAINT fk_wishlist_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. Inventory
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS inventory_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL UNIQUE,
    sku VARCHAR(60) NOT NULL UNIQUE,
    product_name VARCHAR(180) NOT NULL,
    quantity_available INT NOT NULL DEFAULT 0,
    quantity_reserved INT NOT NULL DEFAULT 0,
    low_stock_threshold INT NOT NULL DEFAULT 8,
    warehouse_location VARCHAR(120) NOT NULL DEFAULT 'Hyderabad Fulfillment Hub',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. Shopping Cart
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS carts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    auth_user_id BIGINT NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_cart_user FOREIGN KEY (auth_user_id) REFERENCES auth_users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(180) NOT NULL,
    product_sku VARCHAR(60),
    image_url VARCHAR(500),
    unit_price DECIMAL(12, 2) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_cart_items_cart FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_items_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE KEY uk_cart_product (cart_id, product_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. Orders, Payments, Shipments & Notifications
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(40) NOT NULL UNIQUE,
    auth_user_id BIGINT NOT NULL,
    customer_name VARCHAR(120) NOT NULL,
    customer_email VARCHAR(160) NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'PLACED',
    payment_status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    payment_method VARCHAR(40) NOT NULL DEFAULT 'SIMULATED_CARD',
    payment_reference VARCHAR(80),
    subtotal DECIMAL(12, 2) NOT NULL,
    tax_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    shipping_fee DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(12, 2) NOT NULL,
    shipping_recipient VARCHAR(120) NOT NULL,
    shipping_phone VARCHAR(30) NOT NULL,
    shipping_line1 VARCHAR(200) NOT NULL,
    shipping_line2 VARCHAR(200),
    shipping_city VARCHAR(100) NOT NULL,
    shipping_state VARCHAR(100) NOT NULL,
    shipping_postal_code VARCHAR(20) NOT NULL,
    shipping_country VARCHAR(80) NOT NULL DEFAULT 'India',
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_user FOREIGN KEY (auth_user_id) REFERENCES auth_users(id),
    INDEX idx_orders_user (auth_user_id),
    INDEX idx_orders_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(180) NOT NULL,
    product_sku VARCHAR(60),
    image_url VARCHAR(500),
    unit_price DECIMAL(12, 2) NOT NULL,
    quantity INT NOT NULL,
    line_total DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_ref VARCHAR(60) NOT NULL UNIQUE,
    order_id BIGINT NOT NULL,
    order_number VARCHAR(40) NOT NULL,
    auth_user_id BIGINT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    payment_method VARCHAR(40) NOT NULL,
    status VARCHAR(30) NOT NULL,
    masked_details VARCHAR(120),
    failure_reason VARCHAR(255),
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS shipments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tracking_number VARCHAR(60) NOT NULL UNIQUE,
    order_id BIGINT NOT NULL UNIQUE,
    order_number VARCHAR(40) NOT NULL,
    auth_user_id BIGINT NOT NULL,
    carrier VARCHAR(80) NOT NULL DEFAULT 'NovaExpress Logistics',
    status VARCHAR(40) NOT NULL DEFAULT 'PLACED',
    destination_city VARCHAR(100) NOT NULL,
    destination_state VARCHAR(100) NOT NULL,
    estimated_delivery_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_shipments_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tracking_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shipment_id BIGINT NOT NULL,
    status VARCHAR(40) NOT NULL,
    location VARCHAR(140) NOT NULL,
    description VARCHAR(300) NOT NULL,
    event_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tracking_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    auth_user_id BIGINT NOT NULL,
    recipient_email VARCHAR(160),
    channel VARCHAR(20) NOT NULL DEFAULT 'EMAIL_SIMULATED',
    event_type VARCHAR(60) NOT NULL,
    subject VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    reference_id VARCHAR(80),
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_notifications_user (auth_user_id)
) ENGINE=InnoDB;

-- ============================================================================
-- SEED DATA
-- ============================================================================
INSERT IGNORE INTO auth_users (id, full_name, email, password_hash, role, enabled) VALUES
(1, 'NovaCart Administrator', 'admin@novacart.local', '$2a$10$PLACEHOLDER_UPDATED_BY_SPRING_BOOT_DATA_SEEDER_0000000', 'ROLE_ADMIN', TRUE),
(2, 'Vamsi Merla', 'vamsi@novacart.local', '$2a$10$PLACEHOLDER_UPDATED_BY_SPRING_BOOT_DATA_SEEDER_0000000', 'ROLE_CUSTOMER', TRUE),
(3, 'Ananya Rao', 'ananya@novacart.local', '$2a$10$PLACEHOLDER_UPDATED_BY_SPRING_BOOT_DATA_SEEDER_0000000', 'ROLE_CUSTOMER', TRUE);

INSERT IGNORE INTO user_profiles (id, auth_user_id, full_name, email, phone, bio, default_address_id) VALUES
(1, 1, 'NovaCart Administrator', 'admin@novacart.local', '+91 90000 00001', 'Catalog & fulfillment operations administrator.', NULL),
(2, 2, 'Vamsi Merla', 'vamsi@novacart.local', '+91 98765 43210', 'Design enthusiast & Wipro TalentNext capstone shopper.', 1),
(3, 3, 'Ananya Rao', 'ananya@novacart.local', '+91 98450 11223', 'Home decor & specialty coffee lover.', 2);

INSERT IGNORE INTO addresses (id, auth_user_id, label, recipient_name, phone, line1, line2, city, state, postal_code, country, is_default) VALUES
(1, 2, 'Home', 'Vamsi Merla', '+91 98765 43210', '42 Banjara Hills Road No 12', 'Near KBR Park Gate 2', 'Hyderabad', 'Telangana', '500034', 'India', TRUE),
(2, 3, 'Studio', 'Ananya Rao', '+91 98450 11223', '18 Indiranagar 100 Feet Road', 'Apartment 4B', 'Bengaluru', 'Karnataka', '560038', 'India', TRUE);

INSERT IGNORE INTO categories (id, name, slug, description, image_url, active) VALUES
(1, 'Home & Living', 'home-living', 'Sculptural ceramics, organic textiles, and architectural lighting for calm modern spaces.', '/images/ceramic-pour-over.jpg', TRUE),
(2, 'Everyday Tech', 'everyday-tech', 'Tactile audio, wireless essentials, and refined desktop instruments engineered to endure.', '/images/wireless-headphones.jpg', TRUE),
(3, 'Apparel & Accessories', 'apparel-accessories', 'Heirloom leather goods, breathable merino layers, and timeless everyday carry.', '/images/editorial-craft.jpg', TRUE),
(4, 'Kitchen & Dining', 'kitchen-dining', 'Precision cookware, specialty coffee apparatus, and artisan dining pieces.', '/images/cast-iron-skillet.jpg', TRUE),
(5, 'Wellness & Beauty', 'wellness-beauty', 'Botanical rituals, soothing scents, and mindful daily essentials.', '/images/bamboo-knife-block.jpg', TRUE);

INSERT IGNORE INTO products (
    id, sku, name, slug, short_description, description, price, compare_at_price,
    image_url, gallery_urls, category_id, brand, stock_quantity, rating_avg, review_count, featured, active
) VALUES
(1, 'NC-HL-001', 'Artisan Ceramic Pour-Over Set', 'artisan-ceramic-pour-over-set', 'Hand-glazed matte ivory dripper and carafe resting on a solid walnut coaster.', 'Wheel-thrown in small batches from high-fired stoneware, the Artisan Ceramic Pour-Over Set pairs a thermally stable fluted cone with a 600ml server and oiled walnut trivet.', 5499.00, 6499.00, '/images/ceramic-pour-over.jpg', '/images/ceramic-pour-over.jpg,/images/editorial-craft.jpg', 1, 'Kiln & Grain', 28, 5.00, 2, TRUE, TRUE),
(2, 'NC-HL-002', 'Organic Belgian Linen Throw', 'organic-belgian-linen-throw', 'Stone-washed sage and oatmeal linen blanket with hand-knotted fringe.', 'Woven from 100% European flax linen at 310 GSM, this breathable throw softens effortlessly with every wash. Sized at 140 x 200 cm.', 8999.00, 10499.00, '/images/editorial-craft.jpg', '/images/editorial-craft.jpg', 1, 'Loom House', 19, 5.00, 1, TRUE, TRUE),
(3, 'NC-HL-003', 'Brushed Brass Architectural Lamp', 'brushed-brass-architectural-lamp', 'Sculptural dome table lamp casting a warm ambient halo across desks and consoles.', 'Machined from solid aluminum with an aged brushed brass finish, three-stage touch dimmer, and warm 2700K LED diffuser.', 14999.00, 17500.00, '/images/hero-living.jpg', '/images/hero-living.jpg', 1, 'Atelier Nord', 14, 5.00, 1, TRUE, TRUE),
(4, 'NC-HL-004', 'Matte Stoneware Ribbed Vase', 'matte-stoneware-ribbed-vase', 'Minimalist sand-ivory ceramic vessel ideal for dried botanicals or fresh stems.', 'Subtle vertical fluting and satin unglazed exterior with waterproof glazed interior. Stands 26 cm tall.', 3999.00, 4800.00, '/images/ceramic-pour-over.jpg', '/images/ceramic-pour-over.jpg', 1, 'Kiln & Grain', 36, 4.70, 0, FALSE, TRUE),
(5, 'NC-ET-001', 'Aura ANC Wireless Headphones', 'aura-anc-wireless-headphones', 'Forest green anodized over-ear headphones with 42-hour battery and adaptive ANC.', 'Tuned for natural vocal clarity and deep uncolored bass with brushed brass yokes, memory-foam cushions, and hybrid noise cancellation.', 19999.00, 23999.00, '/images/wireless-headphones.jpg', '/images/wireless-headphones.jpg', 2, 'Aura Audio', 22, 5.00, 2, TRUE, TRUE),
(6, 'NC-ET-002', 'Walnut Mechanical Keyboard', 'walnut-mechanical-keyboard', '75% wireless hot-swappable keyboard in a solid oiled walnut frame.', 'CNC-milled walnut chassis, gasket-mounted tactile switches, and warm ivory/sage double-shot PBT keycaps.', 13999.00, 16499.00, '/images/wireless-headphones.jpg', '/images/wireless-headphones.jpg', 2, 'Keycraft Studio', 16, 5.00, 1, TRUE, TRUE),
(7, 'NC-ET-003', 'Compact Hi-Fi Bookshelf Speaker', 'compact-hi-fi-bookshelf-speaker', 'Mid-century walnut acoustic cabinet with forest green woven wool grille.', 'Custom 4-inch Kevlar woofer and silk-dome tweeter supporting AirPlay 2, Bluetooth aptX HD, and optical audio.', 16499.00, 18999.00, '/images/hero-living.jpg', '/images/hero-living.jpg', 2, 'Aura Audio', 12, 4.65, 0, FALSE, TRUE),
(8, 'NC-ET-004', 'Minimalist Titanium Smartwatch', 'minimalist-titanium-smartwatch', 'Brushed Grade-5 titanium bezel with forest woven leather strap and AMOLED display.', 'Sapphire-crystal 42mm smartwatch with heart-rate monitoring, SpO2, GPS, and 10-day battery life rated to 5 ATM.', 22999.00, 26500.00, '/images/wireless-headphones.jpg', '/images/wireless-headphones.jpg', 2, 'Vektor Time', 9, 5.00, 1, TRUE, TRUE),
(9, 'NC-AA-001', 'Full-Grain Leather Weekender Tote', 'full-grain-leather-weekender-tote', 'Structured cognac vegetable-tanned leather tote with antique brass hardware.', 'Italian vegetable-tanned leather tote with padded 16-inch laptop sleeve and rolled bridle handles.', 17499.00, 20999.00, '/images/editorial-craft.jpg', '/images/editorial-craft.jpg', 3, 'Morrow Leather', 15, 5.00, 1, TRUE, TRUE),
(10, 'NC-AA-002', 'Forest Merino Crewneck Sweater', 'forest-merino-crewneck-sweater', 'Ultra-soft 100% extrafine Australian merino wool knit in deep pine green.', 'Refined 7-gauge rib knit with featherlight warmth and tailored ribbed cuffs.', 10999.00, 12999.00, '/images/editorial-craft.jpg', '/images/editorial-craft.jpg', 3, 'Alder & Loom', 24, 4.75, 0, FALSE, TRUE),
(11, 'NC-AA-003', 'Waxed Canvas Commuter Pack', 'waxed-canvas-commuter-pack', 'Weather-resistant olive waxed canvas backpack with vegetable-tanned leather straps.', '22L commuter pack with solid brass buckles and suspended 15-inch laptop compartment.', 12499.00, 14500.00, '/images/editorial-craft.jpg', '/images/editorial-craft.jpg', 3, 'Morrow Leather', 20, 4.70, 0, FALSE, TRUE),
(12, 'NC-AA-004', 'Polarized Acetate Sunglasses', 'polarized-acetate-sunglasses', 'Hand-polished tortoiseshell acetate frames with brushed gold nose bridge.', 'Plant-based Italian cellulose acetate with Japanese polarized CR-39 UV lenses.', 8499.00, 9999.00, '/images/editorial-craft.jpg', '/images/editorial-craft.jpg', 3, 'Solstice Eyewear', 31, 4.60, 0, FALSE, TRUE),
(13, 'NC-KD-001', 'Enameled Cast Iron Dutch Oven', 'enameled-cast-iron-dutch-oven', '4.2-quart matte forest green Dutch oven crowned with a solid brass lid knob.', 'Heirloom enameled cast iron pot built for slow simmers, roasts, and table presentation.', 13499.00, 15999.00, '/images/cast-iron-skillet.jpg', '/images/cast-iron-skillet.jpg', 4, 'Hearthstone Co.', 17, 5.00, 1, TRUE, TRUE),
(14, 'NC-KD-002', 'Brushed Steel Espresso Maker', 'brushed-steel-espresso-maker', 'Compact dual-thermoblock espresso machine with walnut portafilter accents.', 'PID-controlled 9-bar pump with commercial 58mm stainless portafilter and microfoam steam wand.', 27999.00, 32999.00, '/images/cast-iron-skillet.jpg', '/images/cast-iron-skillet.jpg', 4, 'Crema Lab', 7, 5.00, 1, TRUE, TRUE),
(15, 'NC-KD-003', 'Japanese Damascus Chef Knife', 'japanese-damascus-chef-knife', '67-layer forged steel 8-inch blade balanced with an ergonomic walnut handle.', 'Hand-honed 15-degree VG-10 core blade wrapped in rippling Damascus cladding.', 11499.00, 13499.00, '/images/bamboo-knife-block.jpg', '/images/bamboo-knife-block.jpg', 4, 'Kuroi Forge', 18, 4.85, 0, FALSE, TRUE),
(16, 'NC-KD-004', 'Borosilicate Glass Water Carafe', 'borosilicate-glass-water-carafe', 'Hand-blown fluted bedside carafe with natural cork stopper and matching tumbler.', 'Lightweight heat-resistant 950ml fluted glass carafe with nesting tumbler.', 3499.00, 4200.00, '/images/ceramic-pour-over.jpg', '/images/ceramic-pour-over.jpg', 4, 'Hearthstone Co.', 42, 4.65, 0, FALSE, TRUE),
(17, 'NC-WB-001', 'Cedar & Vetiver Soy Candle', 'cedar-vetiver-soy-candle', 'Hand-poured botanical wax candle in frosted forest glass with brass lid.', 'Notes of Atlas cedarwood, crushed vetiver root, bergamot peel, and amber resin. 60-hour burn.', 3299.00, 3899.00, '/images/hero-living.jpg', '/images/hero-living.jpg', 5, 'Solis Botanica', 48, 5.00, 1, TRUE, TRUE),
(18, 'NC-WB-002', 'Ultrasonic Ceramic Diffuser', 'ultrasonic-ceramic-diffuser', 'Sculptural matte cream porcelain diffuser with whisper-quiet mist output.', 'Up to 14 hours intermittent aromatic mist with auto shut-off safety and warm evening glow.', 5999.00, 7200.00, '/images/ceramic-pour-over.jpg', '/images/ceramic-pour-over.jpg', 5, 'Solis Botanica', 25, 4.72, 0, FALSE, TRUE),
(19, 'NC-WB-003', 'Botanical Vitamin C Serum', 'botanical-vitamin-c-serum', 'Illuminating daily dropper serum crafted with stabilised Vitamin C and sea buckthorn.', 'Antioxidant botanical formula in UV-protective amber glass to brighten and support resilient skin.', 4999.00, 5800.00, '/images/editorial-craft.jpg', '/images/editorial-craft.jpg', 5, 'Verdant Apothecary', 33, 4.82, 0, FALSE, TRUE),
(20, 'NC-WB-004', 'Ceremonial Matcha Whisk Set', 'ceremonial-matcha-whisk-set', 'Matte forest glazed chawan bowl with 80-prong bamboo chasen and scoop.', 'Traditional three-piece matcha ceremony set in deep moss green ceramic and golden bamboo.', 4499.00, 5200.00, '/images/bamboo-knife-block.jpg', '/images/bamboo-knife-block.jpg', 5, 'Kiln & Grain', 29, 5.00, 1, FALSE, TRUE);

INSERT IGNORE INTO product_reviews (id, product_id, auth_user_id, reviewer_name, rating, title, comment, verified_purchase) VALUES
(1, 1, 2, 'Vamsi Merla', 5, 'Morning ritual elevated', 'The heat retention and matte glaze feel extraordinary in person. Pouring feels balanced and calm every single morning.', TRUE),
(2, 1, 3, 'Ananya Rao', 5, 'Beautiful centerpiece', 'Looks straight out of an architecture magazine and brews a wonderfully clean cup of pour-over coffee.', TRUE),
(3, 2, 3, 'Ananya Rao', 5, 'Heirloom softness', 'Gorgeous muted sage tone that pairs beautifully with our neutral living room sofa.', TRUE),
(4, 3, 2, 'Vamsi Merla', 5, 'Warm ambient glow', 'The brass finish is understated and refined. The three-stage dimmer is perfect for late-night reading.', TRUE),
(5, 5, 2, 'Vamsi Merla', 5, 'Remarkable clarity and comfort', 'The forest green and brass colorway stands out without being flashy, and noise cancellation handles café hum effortlessly.', TRUE),
(6, 5, 3, 'Ananya Rao', 5, 'Battery lasts all week', 'Used these on two flights and a full week of work calls without reaching for the charger.', TRUE),
(7, 6, 2, 'Vamsi Merla', 5, 'Tactile perfection', 'Solid walnut frame gives it a wonderful desk presence and the acoustic profile is deeply satisfying.', TRUE),
(8, 8, 2, 'Vamsi Merla', 5, 'Minimalist & accurate', 'Finally a smartwatch that looks like a refined timepiece instead of a mini phone strapped to your wrist.', TRUE),
(9, 9, 3, 'Ananya Rao', 5, 'Built to age gracefully', 'Rich leather aroma, roomy laptop compartment, and strong brass zips.', TRUE),
(10, 13, 3, 'Ananya Rao', 5, 'Even heat every time', 'Made a slow-simmered stew right out of the box and cleanup was effortless.', TRUE),
(11, 14, 2, 'Vamsi Merla', 5, 'Café espresso at home', 'Heats up rapidly and the walnut portafilter feels genuinely solid in hand.', TRUE),
(12, 17, 3, 'Ananya Rao', 5, 'Grounding cedar scent', 'Subtle, natural fragrance that fills the room gently without ever overpowering.', TRUE),
(13, 20, 2, 'Vamsi Merla', 5, 'Lovely craftsmanship', 'The spouted bowl makes whisking smooth, frothy matcha completely mess-free.', TRUE);

INSERT IGNORE INTO wishlist_items (id, auth_user_id, product_id) VALUES
(1, 2, 5), (2, 2, 14), (3, 3, 1);

INSERT IGNORE INTO inventory_items (product_id, sku, product_name, quantity_available, quantity_reserved, low_stock_threshold, warehouse_location) VALUES
(1,  'NC-HL-001', 'Artisan Ceramic Pour-Over Set',    28, 1, 8, 'Hyderabad Fulfillment Hub'),
(2,  'NC-HL-002', 'Organic Belgian Linen Throw',      19, 0, 8, 'Hyderabad Fulfillment Hub'),
(3,  'NC-HL-003', 'Brushed Brass Architectural Lamp', 14, 0, 6, 'Hyderabad Fulfillment Hub'),
(4,  'NC-HL-004', 'Matte Stoneware Ribbed Vase',      36, 0, 10, 'Hyderabad Fulfillment Hub'),
(5,  'NC-ET-001', 'Aura ANC Wireless Headphones',     22, 1, 8, 'Bengaluru Tech Depot'),
(6,  'NC-ET-002', 'Walnut Mechanical Keyboard',       16, 0, 6, 'Bengaluru Tech Depot'),
(7,  'NC-ET-003', 'Compact Hi-Fi Bookshelf Speaker',  12, 0, 5, 'Bengaluru Tech Depot'),
(8,  'NC-ET-004', 'Minimalist Titanium Smartwatch',    9, 0, 8, 'Bengaluru Tech Depot'),
(9,  'NC-AA-001', 'Full-Grain Leather Weekender Tote',15, 0, 6, 'Mumbai Atelier Warehouse'),
(10, 'NC-AA-002', 'Forest Merino Crewneck Sweater',   24, 0, 8, 'Mumbai Atelier Warehouse'),
(11, 'NC-AA-003', 'Waxed Canvas Commuter Pack',       20, 0, 8, 'Mumbai Atelier Warehouse'),
(12, 'NC-AA-004', 'Polarized Acetate Sunglasses',     31, 0, 10, 'Mumbai Atelier Warehouse'),
(13, 'NC-KD-001', 'Enameled Cast Iron Dutch Oven',    17, 0, 6, 'Hyderabad Fulfillment Hub'),
(14, 'NC-KD-002', 'Brushed Steel Espresso Maker',      7, 0, 8, 'Bengaluru Tech Depot'),
(15, 'NC-KD-003', 'Japanese Damascus Chef Knife',     18, 0, 6, 'Hyderabad Fulfillment Hub'),
(16, 'NC-KD-004', 'Borosilicate Glass Water Carafe',  42, 0, 10, 'Hyderabad Fulfillment Hub'),
(17, 'NC-WB-001', 'Cedar & Vetiver Soy Candle',       48, 0, 12, 'Mumbai Atelier Warehouse'),
(18, 'NC-WB-002', 'Ultrasonic Ceramic Diffuser',      25, 0, 8, 'Mumbai Atelier Warehouse'),
(19, 'NC-WB-003', 'Botanical Vitamin C Serum',        33, 0, 10, 'Mumbai Atelier Warehouse'),
(20, 'NC-WB-004', 'Ceremonial Matcha Whisk Set',      29, 0, 8, 'Hyderabad Fulfillment Hub');

INSERT IGNORE INTO orders (
    id, order_number, auth_user_id, customer_name, customer_email, status,
    payment_status, payment_method, payment_reference, subtotal, tax_amount, shipping_fee, total_amount,
    shipping_recipient, shipping_phone, shipping_line1, shipping_line2, shipping_city, shipping_state, shipping_postal_code, shipping_country, notes
) VALUES
(1, 'NC-2026-1001', 2, 'Vamsi Merla', 'vamsi@novacart.local', 'DELIVERED', 'COMPLETED', 'SIMULATED_CARD', 'PAY-SIM-20261001', 25498.00, 4589.64, 0.00, 30087.64, 'Vamsi Merla', '+91 98765 43210', '42 Banjara Hills Road No 12', 'Near KBR Park Gate 2', 'Hyderabad', 'Telangana', '500034', 'India', 'Leave with reception desk.'),
(2, 'NC-2026-1002', 3, 'Ananya Rao', 'ananya@novacart.local', 'SHIPPED', 'COMPLETED', 'SIMULATED_UPI', 'PAY-SIM-20261002', 12298.00, 2213.64, 0.00, 14511.64, 'Ananya Rao', '+91 98450 11223', '18 Indiranagar 100 Feet Road', 'Apartment 4B', 'Bengaluru', 'Karnataka', '560038', 'India', 'Call upon arrival.');

INSERT IGNORE INTO order_items (id, order_id, product_id, product_name, product_sku, image_url, unit_price, quantity, line_total) VALUES
(1, 1, 5, 'Aura ANC Wireless Headphones', 'NC-ET-001', '/images/wireless-headphones.jpg', 19999.00, 1, 19999.00),
(2, 1, 1, 'Artisan Ceramic Pour-Over Set', 'NC-HL-001', '/images/ceramic-pour-over.jpg', 5499.00, 1, 5499.00),
(3, 2, 2, 'Organic Belgian Linen Throw', 'NC-HL-002', '/images/editorial-craft.jpg', 8999.00, 1, 8999.00),
(4, 2, 17, 'Cedar & Vetiver Soy Candle', 'NC-WB-001', '/images/hero-living.jpg', 3299.00, 1, 3299.00);

INSERT IGNORE INTO payments (id, transaction_ref, order_id, order_number, auth_user_id, amount, currency, payment_method, status, masked_details, simulated) VALUES
(1, 'PAY-SIM-20261001', 1, 'NC-2026-1001', 2, 30087.64, 'INR', 'SIMULATED_CARD', 'COMPLETED', 'VISA **** 4242', TRUE),
(2, 'PAY-SIM-20261002', 2, 'NC-2026-1002', 3, 14511.64, 'INR', 'SIMULATED_UPI', 'COMPLETED', 'ananya@upi-sim', TRUE);

INSERT IGNORE INTO shipments (id, tracking_number, order_id, order_number, auth_user_id, carrier, status, destination_city, destination_state, estimated_delivery_date) VALUES
(1, 'NVX-88412001', 1, 'NC-2026-1001', 2, 'NovaExpress Logistics', 'DELIVERED', 'Hyderabad', 'Telangana', '2026-12-20'),
(2, 'NVX-88412002', 2, 'NC-2026-1002', 3, 'NovaExpress Logistics', 'SHIPPED', 'Bengaluru', 'Karnataka', '2026-12-31');

INSERT IGNORE INTO tracking_events (id, shipment_id, status, location, description) VALUES
(1, 1, 'PLACED', 'Hyderabad Fulfillment Hub', 'Order received and confirmed.'),
(2, 1, 'PACKED', 'Hyderabad Fulfillment Hub', 'Items inspected and carefully packed in recycled ivory box.'),
(3, 1, 'SHIPPED', 'Hyderabad Sort Facility', 'Dispatched via NovaExpress ground line.'),
(4, 1, 'OUT_FOR_DELIVERY', 'Banjara Hills Hub', 'With courier partner for final delivery.'),
(5, 1, 'DELIVERED', 'Hyderabad, Telangana', 'Delivered and signed by reception.'),
(6, 2, 'PLACED', 'Mumbai Atelier Warehouse', 'Order confirmed and routed for fulfillment.'),
(7, 2, 'PACKED', 'Mumbai Atelier Warehouse', 'Packaged with protective botanical wrap.'),
(8, 2, 'SHIPPED', 'Bengaluru Regional Hub', 'In transit to Indiranagar delivery center.');

INSERT IGNORE INTO notifications (id, auth_user_id, recipient_email, channel, event_type, subject, message, reference_id, is_read) VALUES
(1, 2, 'vamsi@novacart.local', 'EMAIL_SIMULATED', 'ORDER_PLACED', 'Order Confirmed: NC-2026-1001', 'Thank you for shopping with NovaCart! Your order NC-2026-1001 has been placed.', 'NC-2026-1001', TRUE),
(2, 2, 'vamsi@novacart.local', 'EMAIL_SIMULATED', 'DELIVERY_UPDATED', 'Delivered: NC-2026-1001', 'Your NovaCart shipment NVX-88412001 has been delivered in Hyderabad.', 'NVX-88412001', FALSE),
(3, 3, 'ananya@novacart.local', 'EMAIL_SIMULATED', 'SHIPMENT_DISPATCHED', 'Shipped: NC-2026-1002', 'Your order NC-2026-1002 is on its way via NovaExpress (NVX-88412002).', 'NVX-88412002', FALSE);
