# NovaCart Windows Local Startup Script (Without Docker)
# Usage: .\start-all-windows.ps1 -MysqlPassword "YOUR_LOCAL_MYSQL_PASSWORD"
param(
    [string]$MysqlUser = "root",
    [Parameter(Mandatory=$true)][string]$MysqlPassword,
    [string]$EnableKafka = "false"
)

$ErrorActionPreference = "Stop"
$backendRoot = Join-Path $PSScriptRoot "backend"
$services = @(
    "discovery-server",
    "api-gateway",
    "auth-service",
    "user-service",
    "product-service",
    "inventory-service",
    "cart-service",
    "payment-service",
    "delivery-service",
    "notification-service",
    "order-service"
)

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    Write-Host "Maven (mvn) is not installed on PATH. Please install Apache Maven 3.9+ and re-run." -ForegroundColor Yellow
    exit 1
}

Write-Host "Starting NovaCart microservices in order..." -ForegroundColor Green
foreach ($svc in $services) {
    $svcPath = Join-Path $backendRoot $svc
    $cmd = "`$env:MYSQL_USER='$MysqlUser'; `$env:MYSQL_PASSWORD='$MysqlPassword'; `$env:KAFKA_LISTENER_AUTO_STARTUP='$EnableKafka'; Set-Location '$svcPath'; mvn spring-boot:run"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd -WindowStyle Minimized
    Write-Host "  Launched $svc"
    if ($svc -eq "discovery-server") { Start-Sleep -Seconds 10 } else { Start-Sleep -Seconds 3 }
}

$frontendPath = Join-Path $PSScriptRoot "frontend"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$frontendPath'; npm run dev"
Write-Host "NovaCart frontend starting at http://localhost:5173" -ForegroundColor Cyan
Write-Host "Eureka dashboard: http://localhost:8761" -ForegroundColor Cyan
Write-Host "API Gateway: http://localhost:8080" -ForegroundColor Cyan
