package com.novacart.config;

import com.novacart.auth.entity.AuthUser;
import com.novacart.auth.repository.AuthUserRepository;
import com.novacart.delivery.service.DeliveryService;
import com.novacart.inventory.entity.InventoryItem;
import com.novacart.inventory.repository.InventoryRepository;
import com.novacart.notification.entity.Notification;
import com.novacart.notification.repository.NotificationRepository;
import com.novacart.order.entity.Order;
import com.novacart.order.entity.OrderItem;
import com.novacart.order.repository.OrderRepository;
import com.novacart.payment.entity.Payment;
import com.novacart.payment.repository.PaymentRepository;
import com.novacart.product.entity.Category;
import com.novacart.product.entity.Product;
import com.novacart.product.entity.ProductReview;
import com.novacart.product.repository.CategoryRepository;
import com.novacart.product.repository.ProductRepository;
import com.novacart.product.repository.ProductReviewRepository;
import com.novacart.user.entity.Address;
import com.novacart.user.entity.UserProfile;
import com.novacart.user.entity.WishlistItem;
import com.novacart.user.repository.AddressRepository;
import com.novacart.user.repository.UserProfileRepository;
import com.novacart.user.repository.WishlistRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AuthUserRepository userRepo;
    private final UserProfileRepository profileRepo;
    private final AddressRepository addressRepo;
    private final CategoryRepository categoryRepo;
    private final ProductRepository productRepo;
    private final ProductReviewRepository reviewRepo;
    private final InventoryRepository inventoryRepo;
    private final WishlistRepository wishlistRepo;
    private final OrderRepository orderRepo;
    private final PaymentRepository paymentRepo;
    private final DeliveryService deliveryService;
    private final NotificationRepository notificationRepo;
    private final PasswordEncoder encoder;
    private final String adminPassword;
    private final String customerPassword;

    public DataSeeder(
            AuthUserRepository userRepo, UserProfileRepository profileRepo, AddressRepository addressRepo,
            CategoryRepository categoryRepo, ProductRepository productRepo, ProductReviewRepository reviewRepo,
            InventoryRepository inventoryRepo, WishlistRepository wishlistRepo, OrderRepository orderRepo,
            PaymentRepository paymentRepo, DeliveryService deliveryService, NotificationRepository notificationRepo,
            PasswordEncoder encoder,
            @Value("${novacart.seed.admin-password}") String adminPassword,
            @Value("${novacart.seed.customer-password}") String customerPassword) {
        this.userRepo = userRepo; this.profileRepo = profileRepo; this.addressRepo = addressRepo;
        this.categoryRepo = categoryRepo; this.productRepo = productRepo; this.reviewRepo = reviewRepo;
        this.inventoryRepo = inventoryRepo; this.wishlistRepo = wishlistRepo; this.orderRepo = orderRepo;
        this.paymentRepo = paymentRepo; this.deliveryService = deliveryService; this.notificationRepo = notificationRepo;
        this.encoder = encoder; this.adminPassword = adminPassword; this.customerPassword = customerPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        AuthUser admin = seedUser("NovaCart Administrator", "admin@novacart.local", adminPassword, "ROLE_ADMIN");
        AuthUser vamsi = seedUser("Vamsi Merla", "vamsi@novacart.local", customerPassword, "ROLE_CUSTOMER");
        AuthUser ananya = seedUser("Ananya Rao", "ananya@novacart.local", customerPassword, "ROLE_CUSTOMER");

        if (addressRepo.count() == 0) {
            Address a = new Address();
            a.setAuthUserId(vamsi.getId()); a.setLabel("Home"); a.setRecipientName("Vamsi Merla");
            a.setPhone("+91 98765 43210"); a.setLine1("42 Banjara Hills Road No 12");
            a.setLine2("Near KBR Park Gate 2"); a.setCity("Hyderabad"); a.setState("Telangana");
            a.setPostalCode("500034"); a.setDefaultAddress(true);
            addressRepo.save(a);
        }

        if (categoryRepo.count() == 0) {
            Category c1 = categoryRepo.save(new Category("Home & Living", "home-living", "Sculptural ceramics, organic textiles, and architectural lighting.", "/images/ceramic-pour-over.jpg"));
            Category c2 = categoryRepo.save(new Category("Everyday Tech", "everyday-tech", "Tactile audio, wireless essentials, and refined desktop instruments.", "/images/wireless-headphones.jpg"));
            Category c3 = categoryRepo.save(new Category("Apparel & Accessories", "apparel-accessories", "Heirloom leather goods, breathable merino layers, and everyday carry.", "/images/editorial-craft.jpg"));
            Category c4 = categoryRepo.save(new Category("Kitchen & Dining", "kitchen-dining", "Precision cookware, specialty coffee apparatus, and artisan dining pieces.", "/images/cast-iron-skillet.jpg"));
            Category c5 = categoryRepo.save(new Category("Wellness & Beauty", "wellness-beauty", "Botanical rituals, soothing scents, and mindful daily essentials.", "/images/bamboo-knife-block.jpg"));

            Product p1 = saveProd("NC-HL-001", "Artisan Ceramic Pour-Over Set", "artisan-ceramic-pour-over-set", "Hand-glazed matte ivory dripper and carafe on walnut coaster.", 5499, 6499, "/images/ceramic-pour-over.jpg", c1, "Kiln & Grain", 28, true, 5.0);
            Product p2 = saveProd("NC-HL-002", "Organic Belgian Linen Throw", "organic-belgian-linen-throw", "Stone-washed sage and oatmeal linen blanket with fringe.", 8999, 10499, "/images/editorial-craft.jpg", c1, "Loom House", 19, true, 4.9);
            saveProd("NC-HL-003", "Brushed Brass Architectural Lamp", "brushed-brass-architectural-lamp", "Sculptural dome table lamp casting a warm ambient halo.", 14999, 17500, "/images/hero-living.jpg", c1, "Atelier Nord", 14, true, 4.8);
            saveProd("NC-HL-004", "Matte Stoneware Ribbed Vase", "matte-stoneware-ribbed-vase", "Minimalist sand-ivory ceramic vessel for fresh or dried stems.", 3999, 4800, "/images/ceramic-pour-over.jpg", c1, "Kiln & Grain", 36, false, 4.7);

            Product p5 = saveProd("NC-ET-001", "Aura ANC Wireless Headphones", "aura-anc-wireless-headphones", "Forest green anodized headphones with 42-hour battery and ANC.", 19999, 23999, "/images/wireless-headphones.jpg", c2, "Aura Audio", 22, true, 5.0);
            saveProd("NC-ET-002", "Walnut Mechanical Keyboard", "walnut-mechanical-keyboard", "75% wireless hot-swappable keyboard in solid oiled walnut frame.", 13999, 16499, "/images/wireless-headphones.jpg", c2, "Keycraft Studio", 16, true, 4.9);
            saveProd("NC-ET-003", "Compact Hi-Fi Bookshelf Speaker", "compact-hi-fi-bookshelf-speaker", "Mid-century walnut acoustic cabinet with forest green grille.", 16499, 18999, "/images/hero-living.jpg", c2, "Aura Audio", 12, false, 4.65);
            saveProd("NC-ET-004", "Minimalist Titanium Smartwatch", "minimalist-titanium-smartwatch", "Brushed Grade-5 titanium bezel with forest woven leather strap.", 22999, 26500, "/images/wireless-headphones.jpg", c2, "Vektor Time", 9, true, 4.8);

            saveProd("NC-AA-001", "Full-Grain Leather Weekender Tote", "full-grain-leather-weekender-tote", "Structured cognac vegetable-tanned leather tote with brass hardware.", 17499, 20999, "/images/editorial-craft.jpg", c3, "Morrow Leather", 15, true, 4.9);
            saveProd("NC-AA-002", "Forest Merino Crewneck Sweater", "forest-merino-crewneck-sweater", "Ultra-soft 100% extrafine merino wool knit in deep pine green.", 10999, 12999, "/images/editorial-craft.jpg", c3, "Alder & Loom", 24, false, 4.75);
            saveProd("NC-AA-003", "Waxed Canvas Commuter Pack", "waxed-canvas-commuter-pack", "Weather-resistant olive waxed canvas pack with leather straps.", 12499, 14500, "/images/editorial-craft.jpg", c3, "Morrow Leather", 20, false, 4.7);
            saveProd("NC-AA-004", "Polarized Acetate Sunglasses", "polarized-acetate-sunglasses", "Hand-polished tortoiseshell frames with brushed gold bridge.", 8499, 9999, "/images/editorial-craft.jpg", c3, "Solstice Eyewear", 31, false, 4.6);

            saveProd("NC-KD-001", "Enameled Cast Iron Dutch Oven", "enameled-cast-iron-dutch-oven", "4.2-quart matte forest green Dutch oven with solid brass knob.", 13499, 15999, "/images/cast-iron-skillet.jpg", c4, "Hearthstone Co.", 17, true, 4.95);
            Product p14 = saveProd("NC-KD-002", "Brushed Steel Espresso Maker", "brushed-steel-espresso-maker", "Compact dual-thermoblock espresso machine with walnut portafilter.", 27999, 32999, "/images/cast-iron-skillet.jpg", c4, "Crema Lab", 7, true, 4.9);
            saveProd("NC-KD-003", "Japanese Damascus Chef Knife", "japanese-damascus-chef-knife", "67-layer forged steel 8-inch blade with ergonomic walnut handle.", 11499, 13499, "/images/bamboo-knife-block.jpg", c4, "Kuroi Forge", 18, false, 4.85);
            saveProd("NC-KD-004", "Borosilicate Glass Water Carafe", "borosilicate-glass-water-carafe", "Fluted bedside carafe with natural cork stopper and tumbler.", 3499, 4200, "/images/ceramic-pour-over.jpg", c4, "Hearthstone Co.", 42, false, 4.65);

            saveProd("NC-WB-001", "Cedar & Vetiver Soy Candle", "cedar-vetiver-soy-candle", "Hand-poured botanical wax candle in frosted forest glass.", 3299, 3899, "/images/hero-living.jpg", c5, "Solis Botanica", 48, true, 4.9);
            saveProd("NC-WB-002", "Ultrasonic Ceramic Diffuser", "ultrasonic-ceramic-diffuser", "Sculptural matte cream porcelain diffuser with soft mist.", 5999, 7200, "/images/ceramic-pour-over.jpg", c5, "Solis Botanica", 25, false, 4.72);
            saveProd("NC-WB-003", "Botanical Vitamin C Serum", "botanical-vitamin-c-serum", "Illuminating dropper serum with Vitamin C and sea buckthorn.", 4999, 5800, "/images/editorial-craft.jpg", c5, "Verdant Apothecary", 33, false, 4.82);
            saveProd("NC-WB-004", "Ceremonial Matcha Whisk Set", "ceremonial-matcha-whisk-set", "Matte forest chawan bowl with 80-prong bamboo whisk and scoop.", 4499, 5200, "/images/bamboo-knife-block.jpg", c5, "Kiln & Grain", 29, false, 4.88);

            // Sample reviews
            reviewRepo.saveAll(List.of(
                    new ProductReview(p1.getId(), vamsi.getId(), "Vamsi Merla", 5, "Morning ritual elevated", "The heat retention and matte glaze feel extraordinary in person."),
                    new ProductReview(p1.getId(), ananya.getId(), "Ananya Rao", 5, "Beautiful centerpiece", "Looks straight out of an architecture magazine and brews clean pour-over coffee."),
                    new ProductReview(p5.getId(), vamsi.getId(), "Vamsi Merla", 5, "Remarkable clarity", "The forest green and brass colorway stands out and ANC handles noise effortlessly."),
                    new ProductReview(p14.getId(), vamsi.getId(), "Vamsi Merla", 5, "Café espresso at home", "Heats up rapidly and the walnut portafilter feels genuinely solid.")
            ));
            p1.setReviewCount(2); productRepo.save(p1);
            p5.setReviewCount(1); productRepo.save(p5);
            p14.setReviewCount(1); productRepo.save(p14);

            // Sample wishlist
            wishlistRepo.save(new WishlistItem(vamsi.getId(), p5.getId()));
            wishlistRepo.save(new WishlistItem(vamsi.getId(), p14.getId()));

            // Sample order for Vamsi
            if (orderRepo.count() == 0) {
                Order o = new Order();
                o.setOrderNumber("NC-2026-1001");
                o.setAuthUserId(vamsi.getId());
                o.setCustomerName("Vamsi Merla");
                o.setCustomerEmail(vamsi.getEmail());
                o.setStatus("DELIVERED");
                o.setPaymentStatus("COMPLETED");
                o.setPaymentMethod("SIMULATED_CARD");
                o.setPaymentReference("PAY-SIM-20261001");
                o.setSubtotal(BigDecimal.valueOf(25498.00));
                o.setTaxAmount(BigDecimal.valueOf(4589.64));
                o.setShippingFee(BigDecimal.ZERO);
                o.setTotalAmount(BigDecimal.valueOf(30087.64));
                o.setShippingRecipient("Vamsi Merla");
                o.setShippingPhone("+91 98765 43210");
                o.setShippingLine1("42 Banjara Hills Road No 12");
                o.setShippingCity("Hyderabad");
                o.setShippingState("Telangana");
                o.setShippingPostalCode("500034");
                OrderItem i1 = new OrderItem(); i1.setOrder(o); i1.setProductId(p5.getId()); i1.setProductName(p5.getName()); i1.setProductSku(p5.getSku()); i1.setImageUrl(p5.getImageUrl()); i1.setUnitPrice(p5.getPrice()); i1.setQuantity(1); i1.setLineTotal(p5.getPrice());
                OrderItem i2 = new OrderItem(); i2.setOrder(o); i2.setProductId(p1.getId()); i2.setProductName(p1.getName()); i2.setProductSku(p1.getSku()); i2.setImageUrl(p1.getImageUrl()); i2.setUnitPrice(p1.getPrice()); i2.setQuantity(1); i2.setLineTotal(p1.getPrice());
                o.getItems().add(i1); o.getItems().add(i2);
                o = orderRepo.save(o);

                Payment pay = new Payment();
                pay.setTransactionRef("PAY-SIM-20261001"); pay.setOrderId(o.getId()); pay.setOrderNumber(o.getOrderNumber());
                pay.setAuthUserId(vamsi.getId()); pay.setAmount(o.getTotalAmount()); pay.setPaymentMethod("SIMULATED_CARD");
                pay.setStatus("COMPLETED"); pay.setMaskedDetails("VISA **** 4242");
                paymentRepo.save(pay);

                deliveryService.createShipment(o.getId(), o.getOrderNumber(), vamsi.getId(), "Hyderabad", "Telangana");
                deliveryService.appendStatus(o.getId(), "PACKED", "Hyderabad Fulfillment Hub", "Items carefully packed.");
                deliveryService.appendStatus(o.getId(), "SHIPPED", "Hyderabad Sort Facility", "Dispatched via NovaExpress.");
                deliveryService.appendStatus(o.getId(), "DELIVERED", "Hyderabad, Telangana", "Delivered and signed by reception.");
                notificationRepo.save(new Notification(vamsi.getId(), vamsi.getEmail(), "ORDER_PLACED",
                        "Order Confirmed: NC-2026-1001", "Your order NC-2026-1001 has been delivered.", "NC-2026-1001"));
            }
            log.info("Seeded NovaCart demo catalog (5 categories, 20 products, inventory, reviews, and sample order).");
        }
    }

    private AuthUser seedUser(String name, String email, String rawPass, String role) {
        AuthUser u = userRepo.findByEmailIgnoreCase(email).map(existing -> {
            if (existing.getPasswordHash() == null || existing.getPasswordHash().contains("PLACEHOLDER")) {
                existing.setPasswordHash(encoder.encode(rawPass));
                return userRepo.save(existing);
            }
            return existing;
        }).orElseGet(() -> userRepo.save(new AuthUser(name, email, encoder.encode(rawPass), role)));
        profileRepo.findByAuthUserId(u.getId()).orElseGet(() -> profileRepo.save(new UserProfile(u.getId(), name, email)));
        return u;
    }

    private Product saveProd(String sku, String name, String slug, String shortDesc, double price, double compare,
                             String img, Category cat, String brand, int stock, boolean featured, double rating) {
        Product p = new Product();
        p.setSku(sku); p.setName(name); p.setSlug(slug); p.setShortDescription(shortDesc);
        p.setDescription(shortDesc + " Crafted with honest materials and thoughtful proportion for lasting everyday use.");
        p.setPrice(BigDecimal.valueOf(price)); p.setCompareAtPrice(BigDecimal.valueOf(compare));
        p.setImageUrl(img); p.setGalleryUrls(img); p.setCategory(cat); p.setBrand(brand);
        p.setStockQuantity(stock); p.setFeatured(featured); p.setActive(true);
        p.setRatingAvg(BigDecimal.valueOf(rating)); p.setReviewCount(0);
        p = productRepo.save(p);

        InventoryItem inv = new InventoryItem();
        inv.setProductId(p.getId()); inv.setSku(sku); inv.setProductName(name);
        inv.setQuantityAvailable(stock); inv.setLowStockThreshold(8);
        inventoryRepo.save(inv);
        return p;
    }
}
