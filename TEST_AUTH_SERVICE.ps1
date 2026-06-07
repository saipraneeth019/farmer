#!/usr/bin/env pwsh
# Auth Service Diagnostic Script

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Auth Service - Diagnostic Check" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$projectPath = "c:\Users\saiprane\project"

# Check 1: MySQL Connection
Write-Host "[1/4] Checking MySQL Connection..." -ForegroundColor Yellow
Write-Host "MySQL should be running on localhost:3306" -ForegroundColor White
Write-Host "Username: root" -ForegroundColor White
Write-Host "Password: Praneeth@123" -ForegroundColor White
Write-Host ""

# Check 2: Eureka Server
Write-Host "[2/4] Checking Eureka Server..." -ForegroundColor Yellow
Write-Host "Eureka should be running on http://localhost:8761" -ForegroundColor White
Write-Host ""

# Check 3: Build Auth Service
Write-Host "[3/4] Building Auth Service..." -ForegroundColor Yellow
Set-Location $projectPath
mvn -pl auth-service clean install -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "Build failed!" -ForegroundColor Red
    Write-Host "Check the error messages above." -ForegroundColor Red
    pause
    exit 1
}

Write-Host ""
Write-Host "✓ Build successful!" -ForegroundColor Green
Write-Host ""

# Check 4: Run Auth Service with detailed output
Write-Host "[4/4] Starting Auth Service..." -ForegroundColor Yellow
Write-Host "Watch for these messages:" -ForegroundColor White
Write-Host "  - 'Started AuthServiceApplication'" -ForegroundColor Green
Write-Host "  - 'Registering with Eureka'" -ForegroundColor Green
Write-Host "  - 'Tomcat started on port(s): 8085'" -ForegroundColor Green
Write-Host ""

Set-Location $projectPath
mvn -pl auth-service spring-boot:run

