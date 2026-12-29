# Faculty Demo Walkthrough & Viva Preparation

## 5-Minute Live Demonstration Script
1. **Home Page (`http://localhost:5173`)**: Show the warm ivory/forest green editorial layout, hero photography, category collections, and featured items.
2. **Shop Catalog (`/shop`)**: Demonstrate live search (e.g., `"ceramic"` or `"headphones"`), category filter, price sorting, and pagination backed by `product-service`.
3. **Product Details (`/products/1`)**: Show stock badge, SKU, ratings, and existing verified reviews.
4. **Customer Login (`/login`)**: Sign in as `vamsi@novacart.local` / `Customer@123` (JWT stored and attached via Axios interceptor).
5. **Wishlist & Cart**: Save an item to Wishlist, add 2 products to the Shopping Bag, update quantity, and show persisted state.
6. **Simulated Checkout (`/checkout`)**:
   - First show the **Academic Simulated Payment** banner.
   - Complete an order using `VISA **** 4242` → lands on Order Confirmation (`NC-2026-xxxx`).
   - Mention that entering `0000` demonstrates graceful payment failure handling.
7. **Order Tracking (`/orders`)**: Expand the new order to show the NovaExpress tracking timeline.
8. **Admin Operations (`/admin`)**: Sign in as `admin@novacart.local` / `Admin@123`, show KPI dashboard, low-stock alerts, update stock in Inventory, and advance an order from `PLACED` → `SHIPPED` (re-check as customer to show live timeline update!).
9. **Backend Architecture**: Open Eureka (`http://localhost:8761`), Swagger UI (`http://localhost:8083/swagger-ui.html`), and MySQL Workbench schemas (`novacart_*`).

## Likely Viva Questions & Crisp Answers
- **Why microservices instead of a monolith?** Each business domain (auth, catalog, inventory, cart, orders, payments, delivery, notifications) scales and deploys independently with its own MySQL schema.
- **How does JWT authentication work?** `auth-service` hashes passwords with BCrypt, issues a signed HS256 JWT containing `userId`, `fullName`, and `role`, and the React frontend sends `Authorization: Bearer <token>` on every API request.
- **How do you prevent cascading failures?** `api-gateway` uses **Resilience4j Circuit Breaker** with a `/fallback/{service}` endpoint returning HTTP 503 if any microservice is unavailable.
- **Why Kafka?** Placing an order notifies inventory, delivery, and notifications asynchronously without blocking checkout.
