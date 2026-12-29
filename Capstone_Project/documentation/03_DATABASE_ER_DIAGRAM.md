# Database Entity-Relationship Diagram

```mermaid
erDiagram
    AUTH_USERS ||--o| USER_PROFILES : "auth_user_id"
    AUTH_USERS ||--o{ ADDRESSES : "auth_user_id"
    AUTH_USERS ||--o{ WISHLIST_ITEMS : "auth_user_id"
    CATEGORIES ||--o{ PRODUCTS : "category_id"
    PRODUCTS ||--o{ PRODUCT_REVIEWS : "product_id"
    PRODUCTS ||--|| INVENTORY_ITEMS : "product_id"
    PRODUCTS ||--o{ INVENTORY_MOVEMENTS : "product_id"
    AUTH_USERS ||--o| CARTS : "auth_user_id"
    CARTS ||--o{ CART_ITEMS : "cart_id"
    AUTH_USERS ||--o{ ORDERS : "auth_user_id"
    ORDERS ||--o{ ORDER_ITEMS : "order_id"
    ORDERS ||--o| PAYMENTS : "order_id"
    ORDERS ||--o| SHIPMENTS : "order_id"
    SHIPMENTS ||--o{ TRACKING_EVENTS : "shipment_id"
    AUTH_USERS ||--o{ NOTIFICATIONS : "auth_user_id"

    AUTH_USERS {
        bigint id PK
        string full_name
        string email UK
        string password_hash
        string role
    }
    PRODUCTS {
        bigint id PK
        string sku UK
        string name
        decimal price
        bigint category_id FK
        int stock_quantity
        decimal rating_avg
    }
    ORDERS {
        bigint id PK
        string order_number UK
        bigint auth_user_id
        string status
        string payment_status
        decimal total_amount
    }
    SHIPMENTS {
        bigint id PK
        string tracking_number UK
        bigint order_id UK
        string status
    }
```

Each logical relationship across service boundaries uses identifier references (`auth_user_id`, `product_id`, `order_id`) rather than cross-database foreign keys, preserving microservice independence.
