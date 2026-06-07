@echo off
echo ============================================
echo FINAL FIX FOR AUTHENTICATION
echo ============================================
echo.

echo STEP 1: Delete ALL compiled files
echo.
rmdir /s /q farmer-service\target 2>nul
rmdir /s /q dealer-service\target 2>nul
rmdir /s /q transaction-service\target 2>nul
rmdir /s /q admin-service\target 2>nul
rmdir /s /q auth-service\target 2>nul
rmdir /s /q api-gateway\target 2>nul
rmdir /s /q eureka-server\target 2>nul
echo Target directories deleted.
echo.

echo STEP 2: Verify configuration fixes
echo.
echo Checking farmer-service SecurityConfig...
findstr /C:"requestMatchers.*/api/farmers" farmer-service\src\main\java\com\cropdeal\farmer\config\SecurityConfig.java >nul
if %errorlevel% equ 0 (
    echo   ✓ Farmer registration is PUBLIC
) else (
    echo   ✗ Farmer registration requires auth
)

echo Checking SecurityAutoConfiguration exclusion...
findstr /C:"SecurityAutoConfiguration" farmer-service\src\main\resources\application.yml >nul
if %errorlevel% equ 0 (
    echo   ✗ Security is DISABLED in application.yml
) else (
    echo   ✓ Security is ENABLED in application.yml
)

echo Checking config-repo files...
findstr /C:"SecurityAutoConfiguration" config-repo\farmer-service.yml >nul
if %errorlevel% equ 0 (
    echo   ✗ Config server still disables security
) else (
    echo   ✓ Config server enables security
)
echo.

echo STEP 3: Rebuild everything
echo.
call mvn clean compile -q
if %errorlevel% neq 0 (
    echo Error: Build failed!
    exit /b 1
)
echo Build successful!
echo.

echo STEP 4: RESTART ALL SERVICES (MANDATORY)
echo.
echo Stop all services, then start in order:
echo 1. eureka-server
echo 2. auth-service
echo 3. api-gateway
echo 4. farmer-service
echo 5. dealer-service
echo 6. transaction-service
echo 7. admin-service
echo.
echo Wait 30 seconds for services to register.
echo.

echo STEP 5: TEST
echo.
echo Test 1: Register a farmer (should work):
echo   POST http://localhost:8080/api/farmers
echo   {"name":"Test","email":"test@example.com","password":"test123","location":"Test"}
echo.
echo Test 2: Get farmers list WITHOUT token (should get 401):
echo   GET http://localhost:8080/api/farmers
echo   Expected: 401 Unauthorized
echo.
echo Test 3: Get farmers list WITH token (should work):
echo   1. First register user: POST /api/auth/register
echo   2. Login: POST /api/auth/login (get token)
echo   3. GET /api/farmers with Authorization: Bearer <token>
echo.
pause