#!/usr/bin/env pwsh
# Crop Deal Microservices - Clear Ports and Run All Services

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Crop Deal - Clear Ports & Restart" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$ports = @(8761, 8085, 8081, 8082, 8083, 8084)
$projectPath = "c:\Users\saiprane\project"

# Step 1: Kill all processes on ports
Write-Host "[1/3] Killing all processes on ports..." -ForegroundColor Yellow

foreach ($port in $ports) {
    Write-Host "Clearing port $port..." -ForegroundColor Green
    
    $process = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue
    if ($process) {
        $pid = $process.OwningProcess
        Stop-Process -Id $pid -Force -ErrorAction SilentlyContinue
        Write-Host "  ✓ Killed process on port $port" -ForegroundColor Green
    } else {
        Write-Host "  ✓ Port $port is already free" -ForegroundColor Green
    }
}

Write-Host ""
Write-Host "Waiting 5 seconds for ports to fully release..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

# Step 2: Clean and Build
Write-Host ""
Write-Host "[2/3] Cleaning and Building all services..." -ForegroundColor Yellow
Set-Location $projectPath

Write-Host "Running: mvn clean install" -ForegroundColor Cyan
mvn clean install -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "Build failed! Check errors above." -ForegroundColor Red
    pause
    exit 1
}

Write-Host ""
Write-Host "✓ Build completed successfully!" -ForegroundColor Green
Write-Host ""

# Step 3: Start Services
Write-Host "[3/3] Starting all services in separate windows..." -ForegroundColor Yellow
Write-Host ""

$services = @(
    @{name="eureka-server"; port=8761; order=1},
    @{name="auth-service"; port=8085; order=2},
    @{name="farmer-service"; port=8081; order=3},
    @{name="dealer-service"; port=8082; order=4},
    @{name="transaction-service"; port=8083; order=5},
    @{name="admin-service"; port=8084; order=6}
)

foreach ($service in $services) {
    $serviceName = $service.name
    $port = $service.port
    $order = $service.order
    
    Write-Host "[$order/6] Starting $serviceName (Port $port)..." -ForegroundColor Green
    
    $command = "cd $projectPath; mvn -pl $serviceName spring-boot:run"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $command -WindowStyle Normal
    
    Start-Sleep -Seconds 3
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "All Services Started!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "⏳ Waiting 60 seconds for services to fully initialize..." -ForegroundColor Yellow
Start-Sleep -Seconds 60

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Verify Services" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Open these URLs in your browser:" -ForegroundColor Yellow
Write-Host ""
Write-Host "1. Eureka (Service Registry):" -ForegroundColor Cyan
Write-Host "   http://10.110.181.240:8761" -ForegroundColor White
Write-Host ""
Write-Host "2. Auth Service Swagger:" -ForegroundColor Cyan
Write-Host "   http://10.110.181.240:8085/swagger-ui.html" -ForegroundColor White
Write-Host ""
Write-Host "3. Farmer Service Swagger:" -ForegroundColor Cyan
Write-Host "   http://10.110.181.240:8081/swagger-ui.html" -ForegroundColor White
Write-Host ""
Write-Host "4. Dealer Service Swagger:" -ForegroundColor Cyan
Write-Host "   http://10.110.181.240:8082/swagger-ui.html" -ForegroundColor White
Write-Host ""
Write-Host "5. Transaction Service Swagger:" -ForegroundColor Cyan
Write-Host "   http://10.110.181.240:8083/swagger-ui.html" -ForegroundColor White
Write-Host ""
Write-Host "6. Admin Service Swagger:" -ForegroundColor Cyan
Write-Host "   http://10.110.181.240:8084/swagger-ui.html" -ForegroundColor White
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Quick Test" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "1. Open Auth Swagger: http://10.110.181.240:8085/swagger-ui.html" -ForegroundColor Yellow
Write-Host "2. Find POST /api/auth/login" -ForegroundColor Yellow
Write-Host "3. Enter credentials:" -ForegroundColor Yellow
Write-Host "   {" -ForegroundColor White
Write-Host "     ""email"": ""admin@cropdeal.com""," -ForegroundColor White
Write-Host "     ""password"": ""admin@123""" -ForegroundColor White
Write-Host "   }" -ForegroundColor White
Write-Host "4. Click Execute" -ForegroundColor Yellow
Write-Host "5. Copy the token" -ForegroundColor Yellow
Write-Host "6. Open Farmer Swagger: http://10.110.181.240:8081/swagger-ui.html" -ForegroundColor Yellow
Write-Host "7. Click Authorize and paste: Bearer <token>" -ForegroundColor Yellow
Write-Host "8. Test any endpoint!" -ForegroundColor Yellow
Write-Host ""

Write-Host "========================================" -ForegroundColor Green
Write-Host "✓ All Done! Services are running." -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
