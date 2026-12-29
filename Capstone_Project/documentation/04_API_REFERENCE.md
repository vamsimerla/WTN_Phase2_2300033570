# NovaCart REST API Reference (Via API Gateway `:8080`)

## AuthService (`8081`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/register` | Register a customer account & return JWT |
| `POST` | `/api/auth/login` | Authenticate & return JWT |
| `GET` | `/api/auth/me` | Current user from Bearer JWT |
| `GET` | `/api/auth/validate` | Validate Bearer JWT |
| `GET` | `/api/auth/admin/users` | Admin: list all registered accounts |

## UserService (`8082`)
| Method | Endpoint | Description |
|---|---|---|
| `GET/PUT` | `/api/users/{authUserId}` | Read / update profile |
| `GET/POST` | `/api/addresses/{authUserId}` | List / add shipping addresses |
| `DELETE` | `/api/addresses/{authUserId}/{id}` | Delete address |
| `GET/POST/DELETE` | `/api/wishlist/{authUserId}[/{productId}]` | Manage customer wishlist |

## ProductService (`8083`)
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/products` | Search (`q`), filter (`category`, `minPrice`, `maxPrice`), `sort`, `page`, `size` |
| `GET` | `/api/products/featured` | Featured homepage products |
| `GET` | `/api/products/batch?ids=1,2` | Fetch products by IDs |
| `GET/POST/PUT/DELETE` | `/api/products[/{id}]` | Product CRUD |
| `GET/POST/PUT/DELETE` | `/api/categories[/{id}]` | Category CRUD |
| `GET/POST` | `/api/products/{id}/reviews` | List / submit reviews (auto-updates rating avg) |

## InventoryService (`8084`)
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/inventory` | All SKU inventory records |
| `GET` | `/api/inventory/low-stock` | Items below threshold |
| `PUT` | `/api/inventory/{productId}` | Restock / update threshold |
| `POST` | `/api/inventory/{productId}/reserve` | Reserve stock on checkout |

## CartService (`8085`)
| Method | Endpoint | Description |
|---|---|---|
| `GET/DELETE` | `/api/cart/{userId}` | Get or clear shopping cart |
| `POST` | `/api/cart/{userId}/items` | Add item |
| `PUT/DELETE` | `/api/cart/{userId}/items/{productId}` | Update qty / remove item |

## OrderService (`8086`), PaymentService (`8087`), DeliveryService (`8088`), NotificationService (`8089`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/orders` | Orchestrates inventory reserve → simulated payment → shipment → cart clear → Kafka event |
| `GET` | `/api/orders` / `/api/orders/user/{userId}` | Admin all orders / Customer history |
| `GET` | `/api/orders/summary/admin` | Revenue & order KPI summary |
| `PATCH` | `/api/orders/{id}/status` | Update status & append delivery tracking event |
| `POST` | `/api/payments/process` | Simulated payment (`*0000` triggers decline) |
| `GET` | `/api/deliveries/order/{orderId}` | Shipment + tracking event timeline |
| `GET` | `/api/notifications/user/{userId}` | Simulated customer notifications |
