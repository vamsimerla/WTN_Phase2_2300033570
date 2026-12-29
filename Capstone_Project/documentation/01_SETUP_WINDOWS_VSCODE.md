# Windows & VS Code Setup Guide (Simplified Architecture)

## 1. Software Prerequisites
- **Java JDK 21** (portable Temurin JDK 21 LTS is in `C:\Users\Admin\.gemini\antigravity\scratch\tools\jdk-21.0.13.1+2`)
- **Apache Maven 3.9+** (portable Maven 3.9.9 is in `C:\Users\Admin\.gemini\antigravity\scratch\tools\apache-maven-3.9.9`)
- **MySQL Server 8.0 & MySQL Workbench 8.0 CE** (installed on your machine)
- **Node.js & npm** (installed on your machine)
- **VS Code**

## 2. Database Setup (One Time in MySQL Workbench)
1. Open **MySQL Workbench 8.0 CE** and connect to your local `root` instance.
2. Open and execute `Capstone_Project/database/01_novacart_single_db.sql`.
3. Optionally run `Capstone_Project/database/02_verify_single_db.sql` to verify row counts (20 products, 5 categories, 4 reviews, 1 sample order).

## 3. Running NovaCart (Two Simple Commands)

### Terminal 1 — Backend (`http://localhost:8080`)
```powershell
cd C:\Users\Admin\.gemini\antigravity\scratch\WTN-FullStack-Practice\Capstone_Project\backend
$env:JAVA_HOME = "C:\Users\Admin\.gemini\antigravity\scratch\tools\jdk-21.0.13.1+2"
$env:MYSQL_PASSWORD = "YOUR_LOCAL_MYSQL_PASSWORD"
& "C:\Users\Admin\.gemini\antigravity\scratch\tools\apache-maven-3.9.9\bin\mvn.cmd" spring-boot:run
```
*(Or use `.\start-novacart.ps1 -MysqlPassword "YOUR_LOCAL_MYSQL_PASSWORD"` from `Capstone_Project/`.)*

### Terminal 2 — Frontend (`http://localhost:5173`)
```powershell
cd C:\Users\Admin\.gemini\antigravity\scratch\WTN-FullStack-Practice\Capstone_Project\frontend
npm run dev
```

Open **http://localhost:5173** in your browser.
Swagger UI is at **http://localhost:8080/swagger-ui.html**.
