-- ============================================================================
-- NovaCart E-Commerce Platform - Realistic Sample Seed Data
-- Run AFTER 02_schema_and_tables.sql
-- Note: Demo account passwords are also ensured by AuthService DataSeeder
--       using BCryptPasswordEncoder at startup:
--       Admin:    admin@novacart.local   / Admin@123    (ROLE_ADMIN)
--       Customer: vamsi@novacart.local   / Customer@123 (ROLE_CUSTOMER)
--       Customer: ananya@novacart.local  / Customer@123 (ROLE_CUSTOMER)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. Auth Users (BCrypt hashes generated dynamically by AuthService on boot;
--    placeholder hash below is safe to replace via AuthService DataSeeder).
-- ----------------------------------------------------------------------------
USE novacart_auth;

INSERT IGNORE INTO auth_users (id, full_name, email, password_hash, role, enabled) VALUES
(1, 'NovaCart Administrator', 'admin@novacart.local', '$2a$10$PLACEHOLDER_UPDATED_BY_AUTHSERVICE_SEEDER_00000000000000', 'ROLE_ADMIN', TRUE),
(2, 'Vamsi Merla', 'vamsi@novacart.local', '$2a$10$PLACEHOLDER_UPDATED_BY_AUTHSERVICE_SEEDER_00000000000000', 'ROLE_CUSTOMER', TRUE),
(3, 'Ananya Rao', 'ananya@novacart.local', '$2a$10$PLACEHOLDER_UPDATED_BY_AUTHSERVICE_SEEDER_00000000000000', 'ROLE_CUSTOMER', TRUE);

-- ----------------------------------------------------------------------------
-- 2. User Profiles, Addresses & Wishlist
-- ----------------------------------------------------------------------------
USE novacart_user;

INSERT IGNORE INTO user_profiles (id, auth_user_id, full_name, email, phone, bio, default_address_id) VALUES
(1, 1, 'NovaCart Administrator', 'admin@novacart.local', '+91 90000 00001', 'Catalog & fulfillment operations administrator.', NULL),
(2, 2, 'Vamsi Merla', 'vamsi@novacart.local', '+91 98765 43210', 'Design enthusiast & Wipro TalentNext capstone shopper.', 1),
(3, 3, 'Ananya Rao', 'ananya@novacart.local', '+91 98450 11223', 'Home decor & specialty coffee lover.', 2);

INSERT IGNORE INTO addresses (id, auth_user_id, label, recipient_name, phone, line1, line2, city, state, postal_code, country, is_default) VALUES
(1, 2, 'Home', 'Vamsi Merla', '+91 98765 43210', '42 Banjara Hills Road No 12', 'Near KBR Park Gate 2', 'Hyderabad', 'Telangana', '500034', 'India', TRUE),
(2, 3, 'Studio', 'Ananya Rao', '+91 98450 11223', '18 Indiranagar 100 Feet Road', 'Apartment 4B', 'Bengaluru', 'Karnataka', '560038', 'India', TRUE);

INSERT IGNORE INTO wishlist_items (id, auth_user_id, product_id) VALUES
(1, 2, 5),
(2, 2, 14),
(3, 3, 1);

-- ----------------------------------------------------------------------------
-- 3. Categories & 20 Realistic Products (novacart_product)
-- ----------------------------------------------------------------------------
USE novacart_product;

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
(1, 'NC-HL-001', 'Artisan Ceramic Pour-Over Set', 'artisan-ceramic-pour-over-set',
    'Hand-glazed matte ivory dripper and carafe resting on a solid walnut coaster.',
    'Wheel-thrown in small batches from high-fired stoneware, the Artisan Ceramic Pour-Over Set pairs a thermally stable fluted cone with a 600ml server and oiled walnut trivet. Designed to highlight floral notes in single-origin roasts while doubling as a centerpiece on any breakfast table.',
    5499.00, 6499.00, '/images/ceramic-pour-over.jpg', '/images/ceramic-pour-over.jpg,/images/editorial-craft.jpg', 1, 'Kiln & Grain', 28, 4.90, 2, TRUE, TRUE),

(2, 'NC-HL-002', 'Organic Belgian Linen Throw', 'organic-belgian-linen-throw',
    'Stone-washed sage and oatmeal linen blanket with hand-knotted fringe.',
    'Woven from 100% European flax linen at 310 GSM, this breathable throw softens effortlessly with every wash. Generously sized at 140 x 200 cm, it drapes naturally across forest velvet sofas, reading chairs, or layered beds throughout every season.',
    8999.00, 10499.00, '/images/linen-throw-blanket.png', '/images/linen-throw-blanket.png', 1, 'Loom House', 19, 4.80, 1, TRUE, TRUE),

(3, 'NC-HL-003', 'Brushed Brass Architectural Lamp', 'brushed-brass-architectural-lamp',
    'Sculptural dome table lamp casting a warm ambient halo across desks and consoles.',
    'Machined from solid aluminum with an aged brushed brass finish, this minimalist dome lamp features a three-stage touch dimmer and warm 2700K integrated LED diffuser. Weighted at the base with a braided linen cord for timeless bedside or study illumination.',
    14999.00, 17500.00, '/images/brass-table-lamp.png', '/images/brass-table-lamp.png', 1, 'Atelier Nord', 14, 4.75, 1, TRUE, TRUE),

(4, 'NC-HL-004', 'Matte Stoneware Ribbed Vase', 'matte-stoneware-ribbed-vase',
    'Minimalist sand-ivory ceramic vessel ideal for dried botanicals or fresh stems.',
    'Featuring subtle vertical fluting and a satin unglazed exterior with a waterproof glazed interior, the Ribbed Vase brings organic architectural rhythm to bookshelves, sideboards, and dining tables. Stands 26 cm tall with a gently tapered neck.',
    3999.00, 4800.00, '/images/stoneware-vase.png', '/images/stoneware-vase.png', 1, 'Kiln & Grain', 36, 4.70, 0, FALSE, TRUE),

(5, 'NC-ET-001', 'Aura ANC Wireless Headphones', 'aura-anc-wireless-headphones',
    'Forest green anodized over-ear headphones with 42-hour battery and adaptive ANC.',
    'Tuned for natural vocal clarity and deep uncolored bass, the Aura ANC Headphones combine brushed brass yokes, memory-foam lambskin-feel cushions, and dual-mic hybrid noise cancellation. Includes USB-C fast charging and a woven canvas travel case.',
    19999.00, 23999.00, '/images/wireless-headphones.jpg', '/images/wireless-headphones.jpg', 2, 'Aura Audio', 22, 4.95, 2, TRUE, TRUE),

(6, 'NC-ET-002', 'Walnut Mechanical Keyboard', 'walnut-mechanical-keyboard',
    '75% wireless hot-swappable keyboard in a solid oiled walnut frame.',
    'Elevate every keystroke with a CNC-milled walnut chassis, gasket-mounted tactile switches, and warm ivory/sage double-shot PBT keycaps. Supports Bluetooth 5.2 across three devices, 2.4GHz low-latency wireless, and wired USB-C connectivity.',
    13999.00, 16499.00, '/images/mechanical-keyboard.png', '/images/mechanical-keyboard.png', 2, 'Keycraft Studio', 16, 4.85, 1, TRUE, TRUE),

(7, 'NC-ET-003', 'Compact Hi-Fi Bookshelf Speaker', 'compact-hi-fi-bookshelf-speaker',
    'Mid-century walnut acoustic cabinet with forest green woven wool grille.',
    'Built around a custom 4-inch Kevlar woofer and silk-dome tweeter, this compact wireless speaker fills medium rooms with rich, balanced stereo imaging. Connects via AirPlay 2, Bluetooth aptX HD, optical, or analog AUX.',
    16499.00, 18999.00, '/images/desk-speaker.png', '/images/desk-speaker.png', 2, 'Aura Audio', 12, 4.65, 0, FALSE, TRUE),

(8, 'NC-ET-004', 'Minimalist Titanium Smartwatch', 'minimalist-titanium-smartwatch',
    'Brushed Grade-5 titanium bezel with forest woven leather strap and AMOLED display.',
    'Balancing horological restraint with everyday wellness tracking, this 42mm sapphire-crystal smartwatch offers continuous heart-rate monitoring, SpO2, sleep insights, GPS, and 10-day battery life rated to 5 ATM water resistance.',
    22999.00, 26500.00, '/images/smart-watch.png', '/images/smart-watch.png', 2, 'Vektor Time', 9, 4.80, 1, TRUE, TRUE),

(9, 'NC-AA-001', 'Full-Grain Leather Weekender Tote', 'full-grain-leather-weekender-tote',
    'Structured cognac vegetable-tanned leather tote with antique brass hardware.',
    'Crafted from full-grain Italian vegetable-tanned leather that develops a rich amber patina over years of travel. Features a padded 16-inch laptop sleeve, zippered interior valuables pocket, and reinforced rolled bridle handles.',
    17499.00, 20999.00, '/images/leather-tote.png', '/images/leather-tote.png', 3, 'Morrow Leather', 15, 4.90, 1, TRUE, TRUE),

(10, 'NC-AA-002', 'Forest Merino Crewneck Sweater', 'forest-merino-crewneck-sweater',
    'Ultra-soft 100% extrafine Australian merino wool knit in deep pine green.',
    'Spun in a refined 7-gauge rib structure, the Forest Merino Crewneck balances natural warmth with breathable featherlight comfort. Finished with double-ribbed cuffs, collar, and hem that retain their tailored silhouette season after season.',
    10999.00, 12999.00, '/images/merino-sweater.png', '/images/merino-sweater.png', 3, 'Alder & Loom', 24, 4.75, 0, FALSE, TRUE),

(11, 'NC-AA-003', 'Waxed Canvas Commuter Pack', 'waxed-canvas-commuter-pack',
    'Weather-resistant olive waxed canvas backpack with vegetable-tanned leather straps.',
    'Purpose-built for weekday commutes and weekend escapes, this 22L pack pairs heavy 18oz dry-waxed cotton canvas with solid brass buckles, contoured air-mesh straps, a quick-access passport pocket, and a suspended 15-inch laptop compartment.',
    12499.00, 14500.00, '/images/canvas-backpack.png', '/images/canvas-backpack.png', 3, 'Morrow Leather', 20, 4.70, 0, FALSE, TRUE),

(12, 'NC-AA-004', 'Polarized Acetate Sunglasses', 'polarized-acetate-sunglasses',
    'Hand-polished tortoiseshell acetate frames with brushed gold nose bridge.',
    'Cut from plant-based Italian cellulose acetate and fitted with Japanese polarized CR-39 lenses offering 100% UVA/UVB protection. Five-barrel stainless hinges ensure smooth balance and lasting comfort from dawn drives to sunny cafés.',
    8499.00, 9999.00, '/images/aviator-sunglasses.png', '/images/aviator-sunglasses.png', 3, 'Solstice Eyewear', 31, 4.60, 0, FALSE, TRUE),

(13, 'NC-KD-001', 'Enameled Cast Iron Dutch Oven', 'enameled-cast-iron-dutch-oven',
    '4.2-quart matte forest green Dutch oven crowned with a solid brass lid knob.',
    'Engineered for superior heat retention and self-basting slow simmers, this heirloom cast iron pot transitions seamlessly from stovetop sear to oven roast to table presentation. Coated inside with easy-release sand enamel that resists staining.',
    13499.00, 15999.00, '/images/cast-iron-skillet.jpg', '/images/cast-iron-skillet.jpg', 4, 'Hearthstone Co.', 17, 4.92, 1, TRUE, TRUE),

(14, 'NC-KD-002', 'Brushed Steel Espresso Maker', 'brushed-steel-espresso-maker',
    'Compact dual-thermoblock espresso machine with walnut portafilter accents.',
    'Deliver café-caliber extraction at home with a PID-controlled 9-bar Italian pump, commercial 58mm stainless portafilter, and microfoam steam wand. Ready to brew in under 30 seconds with a minimal counter footprint.',
    27999.00, 32999.00, '/images/espresso-maker.png', '/images/espresso-maker.png', 4, 'Crema Lab', 7, 4.88, 1, TRUE, TRUE),

(15, 'NC-KD-003', 'Japanese Damascus Chef Knife', 'japanese-damascus-chef-knife',
    '67-layer forged steel 8-inch blade balanced with an ergonomic walnut handle.',
    'Hand-honed to a razor-sharp 15-degree edge using a VG-10 core wrapped in rippling Damascus cladding. Perfectly weighted at the bolster for effortless slicing, dicing, and mincing across daily kitchen prep.',
    11499.00, 13499.00, '/images/bamboo-knife-block.jpg', '/images/bamboo-knife-block.jpg', 4, 'Kuroi Forge', 18, 4.85, 0, FALSE, TRUE),

(16, 'NC-KD-004', 'Borosilicate Glass Water Carafe', 'borosilicate-glass-water-carafe',
    'Hand-blown fluted bedside carafe with natural cork stopper and matching tumbler.',
    'Crystal-clear and remarkably lightweight, this heat-resistant 950ml fluted glass carafe keeps infused water, iced tea, or bedside hydration elegantly within reach. Its inverted tumbler nests cleanly over the rim to protect against dust.',
    3499.00, 4200.00, '/images/glass-carafe.png', '/images/glass-carafe.png', 4, 'Hearthstone Co.', 42, 4.65, 0, FALSE, TRUE),

(17, 'NC-WB-001', 'Cedar & Vetiver Soy Candle', 'cedar-vetiver-soy-candle',
    'Hand-poured botanical wax candle in frosted forest glass with brass lid.',
    'Composed with notes of Atlas cedarwood, crushed vetiver root, bergamot peel, and warm amber resin. Clean-burning 100% soy and coconut wax with an unbleached cotton wick provides approximately 60 hours of grounding aroma.',
    3299.00, 3899.00, '/images/botanical-candle.png', '/images/botanical-candle.png', 5, 'Solis Botanica', 48, 4.90, 1, TRUE, TRUE),

(18, 'NC-WB-002', 'Ultrasonic Ceramic Diffuser', 'ultrasonic-ceramic-diffuser',
    'Sculptural matte cream porcelain diffuser with whisper-quiet mist output.',
    'Blending seamlessly into serene interiors, this matte stoneware diffuser disperses fine aromatic mist for up to 8 hours continuously or 14 hours intermittently. Includes auto shut-off safety and a subtle warm evening glow mode.',
    5999.00, 7200.00, '/images/essential-diffuser.png', '/images/essential-diffuser.png', 5, 'Solis Botanica', 25, 4.72, 0, FALSE, TRUE),

(19, 'NC-WB-003', 'Botanical Vitamin C Serum', 'botanical-vitamin-c-serum',
    'Illuminating daily dropper serum crafted with stabilised Vitamin C and sea buckthorn.',
    'Housed in UV-protective amber apothecary glass, this fast-absorbing antioxidant formula blends 15% stabilised Vitamin C, ferulic acid, squalane, and wild rosehip oil to visibly brighten tone and support supple, resilient skin.',
    4999.00, 5800.00, '/images/skincare-serum.png', '/images/skincare-serum.png', 5, 'Verdant Apothecary', 33, 4.82, 0, FALSE, TRUE),

(20, 'NC-WB-004', 'Ceremonial Matcha Whisk Set', 'ceremonial-matcha-whisk-set',
    'Matte forest glazed chawan bowl with 80-prong bamboo chasen and scoop.',
    'Honor slow morning rituals with this traditional three-piece tea set featuring a hand-carved golden bamboo whisk, curved chashaku scoop, and wide-rimmed spouted ceramic bowl glazed in deep moss green.',
    4499.00, 5200.00, '/images/matcha-kit.png', '/images/matcha-kit.png', 5, 'Kiln & Grain', 29, 4.86, 1, FALSE, TRUE);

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

-- ----------------------------------------------------------------------------
-- 4. Inventory Items (novacart_inventory)
-- ----------------------------------------------------------------------------
USE novacart_inventory;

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

-- ----------------------------------------------------------------------------
-- 5. Sample Orders (novacart_order)
-- ----------------------------------------------------------------------------
USE novacart_order;

INSERT IGNORE INTO orders (
    id, order_number, auth_user_id, customer_name, customer_email, status,
    payment_status, payment_method, payment_reference, subtotal, tax_amount, shipping_fee, total_amount,
    shipping_recipient, shipping_phone, shipping_line1, shipping_line2, shipping_city, shipping_state, shipping_postal_code, shipping_country, notes
) VALUES
(1, 'NC-2026-1001', 2, 'Vamsi Merla', 'vamsi@novacart.local', 'DELIVERED',
    'COMPLETED', 'SIMULATED_CARD', 'PAY-SIM-20261001', 25498.00, 4589.64, 0.00, 30087.64,
    'Vamsi Merla', '+91 98765 43210', '42 Banjara Hills Road No 12', 'Near KBR Park Gate 2', 'Hyderabad', 'Telangana', '500034', 'India', 'Leave with reception desk.'),
(2, 'NC-2026-1002', 3, 'Ananya Rao', 'ananya@novacart.local', 'SHIPPED',
    'COMPLETED', 'SIMULATED_UPI', 'PAY-SIM-20261002', 12298.00, 2213.64, 0.00, 14511.64,
    'Ananya Rao', '+91 98450 11223', '18 Indiranagar 100 Feet Road', 'Apartment 4B', 'Bengaluru', 'Karnataka', '560038', 'India', 'Call upon arrival.');

INSERT IGNORE INTO order_items (id, order_id, product_id, product_name, product_sku, image_url, unit_price, quantity, line_total) VALUES
(1, 1, 5, 'Aura ANC Wireless Headphones', 'NC-ET-001', '/images/wireless-headphones.jpg', 19999.00, 1, 19999.00),
(2, 1, 1, 'Artisan Ceramic Pour-Over Set', 'NC-HL-001', '/images/ceramic-pour-over.jpg', 5499.00, 1, 5499.00),
(3, 2, 2, 'Organic Belgian Linen Throw', 'NC-HL-002', '/images/editorial-craft.jpg', 8999.00, 1, 8999.00),
(4, 2, 17, 'Cedar & Vetiver Soy Candle', 'NC-WB-001', '/images/hero-living.jpg', 3299.00, 1, 3299.00);

-- ----------------------------------------------------------------------------
-- 6. Sample Payments (novacart_payment)
-- ----------------------------------------------------------------------------
USE novacart_payment;

INSERT IGNORE INTO payments (id, transaction_ref, order_id, order_number, auth_user_id, amount, currency, payment_method, status, masked_details, simulated) VALUES
(1, 'PAY-SIM-20261001', 1, 'NC-2026-1001', 2, 30087.64, 'INR', 'SIMULATED_CARD', 'COMPLETED', 'VISA **** 4242', TRUE),
(2, 'PAY-SIM-20261002', 2, 'NC-2026-1002', 3, 14511.64, 'INR', 'SIMULATED_UPI', 'COMPLETED', 'ananya@upi-sim', TRUE);

-- ----------------------------------------------------------------------------
-- 7. Sample Shipments & Tracking Events (novacart_delivery)
-- ----------------------------------------------------------------------------
USE novacart_delivery;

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

-- ----------------------------------------------------------------------------
-- 8. Sample Notifications (novacart_notification)
-- ----------------------------------------------------------------------------
USE novacart_notification;

INSERT IGNORE INTO notifications (id, auth_user_id, recipient_email, channel, event_type, subject, message, reference_id, is_read) VALUES
(1, 2, 'vamsi@novacart.local', 'EMAIL_SIMULATED', 'ORDER_PLACED', 'Order Confirmed: NC-2026-1001', 'Thank you for shopping with NovaCart! Your order NC-2026-1001 has been placed.', 'NC-2026-1001', TRUE),
(2, 2, 'vamsi@novacart.local', 'EMAIL_SIMULATED', 'DELIVERY_UPDATED', 'Delivered: NC-2026-1001', 'Your NovaCart shipment NVX-88412001 has been delivered in Hyderabad.', 'NVX-88412001', FALSE),
(3, 3, 'ananya@novacart.local', 'EMAIL_SIMULATED', 'SHIPMENT_DISPATCHED', 'Shipped: NC-2026-1002', 'Your order NC-2026-1002 is on its way via NovaExpress (NVX-88412002).', 'NVX-88412002', FALSE);
