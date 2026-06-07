#!/usr/bin/env pwsh
# Crop Deal Microservices - Automated Build and Run Script

$projectPath = "c:\Users\saiprane\project"
$services = @(
    @{name="eureka-server"; port=8761},
    @{name="auth-service"; port=8085},
    @{name="farmer-service"; port=8081},
    @{name="dealer-service"; port=8082},
    @{name="transaction-service"; port=8083},
    @{name="admin-service"; port=8084}
)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Crop Deal Microservices - Build & Run" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Build
Write-Host "[1/2] Cleaning and Building all services..." -ForegroundColor Yellow
Set-Location $projectPath
mvn clean install

if ($LASTEXITCODE -ne 0) {
    Write-Host "Build failed! Check errors above." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Build completed successfully!" -ForegroundColor Green
Write-Host ""

# Step 2: Start Services
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Services in Separate Windows" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

foreach ($service in $services) {
    $serviceName = $service.name
    $port = $service.port
    
    Write-Host "Starting $serviceName (Port $port)..." -ForegroundColor Green
    
    $command = "cd $projectPath; mvn -pl $serviceName spring-boot:run"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $command -WindowStyle Normal
    
    Start-Sleep -Seconds 2
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "All Services Started!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Verify Services at:" -ForegroundColor Yellow
Write-Host "Eureka: http://10.110.181.240:8761" -ForegroundColor Cyan
Write-Host "Auth Swagger: http://10.110.181.240:8085/swagger-ui.html" -ForegroundColor Cyan
Write-Host "Farmer Swagger: http://10.110.181.240:8081/swagger-ui.html" -ForegroundColor Cyan
Write-Host "Dealer Swagger: http://10.110.181.240:8082/swagger-ui.html" -ForegroundColor Cyan
Write-Host "Transaction Swagger: http://10.110.181.240:8083/swagger-ui.html" -ForegroundColor Cyan
Write-Host "Admin Swagger: http://10.110.181.240:8084/swagger-ui.html" -ForegroundColor Cyan
Write-Host ""

Write-Host "Wait 30-60 seconds for all services to fully start..." -ForegroundColor Yellow
Write-Host "Check Eureka to confirm all services are registered." -ForegroundColor Yellow
