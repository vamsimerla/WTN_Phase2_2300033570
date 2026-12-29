# Troubleshooting Guide

| Issue | Likely Cause | Fix |
|---|---|---|
| `mvn is not recognized` | Apache Maven not installed / not on PATH | Run `winget install Apache.Maven` and restart VS Code. |
| `Access denied for user 'root'@'localhost'` | Wrong or empty `MYSQL_PASSWORD` env var | Set `$env:MYSQL_PASSWORD="your_password"` in the same PowerShell session before running Spring Boot. |
| Frontend shows *"Backend services appear offline"* | API Gateway (`8080`) or `product-service` (`8083`) not started | Start services in the order documented in `01_SETUP_WINDOWS_VSCODE.md`. |
| `Port 8080 already in use` | Another app is occupying port 8080 | Find PID with `netstat -ano | findstr :8080` and stop it via Task Manager or `Stop-Process -Id <PID>`. |
| Kafka connection warnings in logs | Local Kafka broker is not running | Safe to ignore for non-Kafka demos — order placement continues cleanly with simulated fallback. Start Kafka via Docker Compose to see live pub/sub. |
| Login fails with seeded accounts | `auth-service` has not run yet against the SQL placeholder hash | Simply start `auth-service` once — `DataSeeder` automatically encodes demo passwords with BCrypt. |
| JDK version error in Maven | JDK 27 incompatibility with older plugins | Install Temurin JDK 21 LTS and set `JAVA_HOME` to JDK 21. |
