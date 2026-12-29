# NovaCart — Online Shopping and E-Commerce Platform (Simplified Edition)

**Student:** Vamsi Merla  
**Programme:** Wipro TalentNext (WTN) Java Full Stack Phase 2  
**Architecture:** Single Modular Spring Boot 3.4 Backend + React 18 Vite Frontend + Single MySQL 8 Database (`novacart_db`)

> **Preserved Work:** Your original 11-service microservices implementation and multi-database SQL scripts are safely archived (not deleted!) inside `Capstone_Project/backend-microservices-reference/` and `Capstone_Project/database/legacy-microservices/`.

## Quick Start — Only 2 Commands!

### Prerequisites
- **Java JDK 21** (portable copy available in `tools/` if needed)
- **Apache Maven 3.9+** (portable copy available in `tools/` if needed)
- **MySQL Server 8.0** (running)
- **Node.js & npm** (already installed)

### Step 0: Initialize Single Database (one time)
In **MySQL Workbench**, run:
1. `Capstone_Project/database/01_novacart_single_db.sql`
2. `Capstone_Project/database/02_verify_single_db.sql`

### Command 1 — Start Backend (`http://localhost:8080`)
```powershell
cd C:\Users\Admin\.gemini\antigravity\scratch\WTN-FullStack-Practice\Capstone_Project\backend
$env:MYSQL_PASSWORD = "YOUR_LOCAL_MYSQL_PASSWORD"
& "C:\Users\Admin\.gemini\antigravity\scratch\tools\apache-maven-3.9.9\bin\mvn.cmd" spring-boot:run
```
*(Or run `mvn spring-boot:run` if Maven is on your PATH.)*

### Command 2 — Start Frontend (`http://localhost:5173`)
```powershell
cd C:\Users\Admin\.gemini\antigravity\scratch\WTN-FullStack-Practice\Capstone_Project\frontend
npm run dev
```

Open **http://localhost:5173**!

### Demo Accounts (Seeded Automatically)
| Role | Email | Password |
|---|---|---|
| Admin | `admin@novacart.local` | `Admin@123` |
| Customer | `vamsi@novacart.local` | `Customer@123` |
| Customer | `ananya@novacart.local` | `Customer@123` |
