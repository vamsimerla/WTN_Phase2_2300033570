# NovaCart System Architecture (Simplified Modular Monolith)

```mermaid
flowchart TB
    Browser["React 18 + Vite Frontend (5173)"] -->|"REST API (/api/**) + JWT"| App["NovaCart Spring Boot Backend (8080)<br/>Spring Security + JWT + GlobalExceptionHandler"]

    subgraph Modules["Modular Spring Boot Packages"]
        Auth["auth (AuthController, AuthUser)"]
        User["user (UserController, Profiles, Addresses, Wishlist)"]
        Prod["product (ProductController, Categories, Reviews)"]
        Inv["inventory (InventoryController, InventoryService)"]
        Cart["cart (CartController, CartService)"]
        Order["order (OrderController — @Transactional orchestration)"]
        Pay["payment (PaymentController, PaymentService — Simulated)"]
        Del["delivery (DeliveryController, DeliveryService)"]
        Notif["notification (NotificationController)"]
    end

    App --> Modules
    Order --> Inv
    Order --> Pay
    Order --> Del
    Order --> Cart
    Order --> Notif
    Modules --> DB[("Single MySQL 8 Database<br/>novacart_db")]
```

## Key Architectural Highlights
- **Modular Package Structure:** Clean separation into `auth`, `user`, `product`, `inventory`, `cart`, `order`, `payment`, `delivery`, and `notification` with controllers, services, repositories, and JPA entities.
- **Single MySQL Database (`novacart_db`):** All tables live in one schema with proper foreign keys.
- **Atomic Checkout:** `OrderController.placeOrder` runs inside `@Transactional`, processing simulated payment, reserving inventory, creating shipment tracking, clearing the cart, and logging a notification in one consistent transaction.
- **Archived Reference:** The original 11-microservice blueprint is preserved untouched in `backend-microservices-reference/`.
