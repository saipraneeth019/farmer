@echo off
REM Crop Deal Microservices - Build and Run Script

cd /d c:\Users\saiprane\project

echo.
echo ========================================
echo Crop Deal Microservices - Build & Run
echo ========================================
echo.

echo [1/2] Cleaning and Building all services...
call mvn clean install

if %ERRORLEVEL% NEQ 0 (
    echo Build failed! Check errors above.
    pause
    exit /b 1
)

echo.
echo [2/2] Build completed successfully!
echo.
echo ========================================
echo Starting Services...
echo ========================================
echo.
echo IMPORTANT: Open 6 separate Command Prompt windows and run these commands:
echo.
echo Window 1 - Eureka Server (Port 8761):
echo   mvn -pl eureka-server spring-boot:run
echo.
echo Window 2 - Auth Service (Port 8085):
echo   mvn -pl auth-service spring-boot:run
echo.
echo Window 3 - Farmer Service (Port 8081):
echo   mvn -pl farmer-service spring-boot:run
echo.
echo Window 4 - Dealer Service (Port 8082):
echo   mvn -pl dealer-service spring-boot:run
echo.
echo Window 5 - Transaction Service (Port 8083):
echo   mvn -pl transaction-service spring-boot:run
echo.
echo Window 6 - Admin Service (Port 8084):
echo   mvn -pl admin-service spring-boot:run
echo.
echo ========================================
echo Verify Services:
echo ========================================
echo.
echo Eureka: http://10.110.181.240:8761
echo Auth Swagger: http://10.110.181.240:8085/swagger-ui.html
echo Farmer Swagger: http://10.110.181.240:8081/swagger-ui.html
echo Dealer Swagger: http://10.110.181.240:8082/swagger-ui.html
echo Transaction Swagger: http://10.110.181.240:8083/swagger-ui.html
echo Admin Swagger: http://10.110.181.240:8084/swagger-ui.html
echo.
echo ========================================
echo.
pause
