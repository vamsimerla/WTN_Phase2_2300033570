# NovaCart Simplified Two-Service Launcher (Windows PowerShell)
# Usage (MySQL):     .\start-novacart.ps1 -MysqlPassword "YOUR_PASSWORD"
# Usage (Demo H2):   .\start-novacart.ps1 -DemoMode
param(
    [string]$MysqlUser = "root",
    [string]$MysqlPassword = "",
    [switch]$DemoMode
)

$ErrorActionPreference = "Stop"
$capRoot = $PSScriptRoot
$toolsRoot = "C:\Users\Admin\.gemini\antigravity\scratch\tools"
$jdkHome = (Get-ChildItem $toolsRoot -Directory -Filter "jdk-21*" -ErrorAction SilentlyContinue | Select-Object -First 1).FullName
$mvnExe = if (Get-Command mvn -ErrorAction SilentlyContinue) { "mvn" } else { "$toolsRoot\apache-maven-3.9.9\bin\mvn.cmd" }

$javaCmd = if ($jdkHome) { "`$env:JAVA_HOME='$jdkHome'; " } else { "" }
if ($DemoMode) {
    $backendCmd = "${javaCmd}Set-Location '$capRoot\backend'; & '$mvnExe' spring-boot:run '-Dspring-boot.run.profiles=demo'"
    Write-Host "Starting NovaCart Backend in H2 DEMO MODE (http://localhost:8080)..." -ForegroundColor Yellow
} else {
    if (-not $MysqlPassword) {
        Write-Host "Please pass -MysqlPassword or use -DemoMode." -ForegroundColor Red
        exit 1
    }
    $backendCmd = "${javaCmd}`$env:MYSQL_USER='$MysqlUser'; `$env:MYSQL_PASSWORD='$MysqlPassword'; Set-Location '$capRoot\backend'; & '$mvnExe' spring-boot:run"
    Write-Host "Starting NovaCart Backend with MySQL novacart_db (http://localhost:8080)..." -ForegroundColor Green
}

Start-Process powershell -ArgumentList "-NoExit", "-Command", $backendCmd
Start-Sleep -Seconds 3
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$capRoot\frontend'; npm run dev"

Write-Host "Frontend starting at http://localhost:5173" -ForegroundColor Cyan
Write-Host "Swagger UI at http://localhost:8080/swagger-ui.html" -ForegroundColor Cyan
