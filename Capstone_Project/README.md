# NovaCart — Capstone Project (Simplified Modular Stack)

A complete, student-friendly, full-stack e-commerce platform:
- **Frontend:** React 18 + Vite (`http://localhost:5173`) — warm ivory, forest green & gold editorial theme with 16 pages
- **Backend:** Single modular Spring Boot 3.4.3 REST API (`http://localhost:8080`) — clean `auth`, `user`, `product`, `inventory`, `cart`, `order`, `payment`, `delivery`, `notification` packages + Spring Security + JWT + Swagger UI (`/swagger-ui.html`)
- **Database:** Single MySQL 8 database (`novacart_db`) with proper foreign keys, 5 categories, 20 realistic products, reviews, wishlist, inventory, sample order, payment ledger, shipment timeline, and notifications
- **No Docker, No Kafka, No Eureka, No API Gateway required!**

## Easy Windows Startup Helper
```powershell
cd Capstone_Project
.\start-novacart.ps1 -MysqlPassword "YOUR_LOCAL_MYSQL_PASSWORD"
```
To launch in **in-memory demo mode (no MySQL password needed for a quick preview)**:
```powershell
.\start-novacart.ps1 -DemoMode
```

## Archived Microservices Reference
The earlier 11-service microservices implementation is preserved untouched in:
- `backend-microservices-reference/`
- `database/legacy-microservices/`

## Swagger / OpenAPI Documentation
Once the backend is running, open **http://localhost:8080/swagger-ui.html**.
