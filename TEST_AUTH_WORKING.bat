@echo off
echo ============================================
echo Testing Authentication is Working
echo ============================================
echo.

echo 1. Checking if services are compiled with authentication...
echo.

echo Farmer Service SecurityConfig:
findstr /C:".anyRequest().authenticated()" farmer-service\src\main\java\com\cropdeal\farmer\config\SecurityConfig.java >nul
if %errorlevel% equ 0 (
    echo   ✓ Requires authentication
) else (
    echo   ✗ Does not require authentication
)

echo Farmer Service JWT Filter:
if exist "farmer-service\src\main\java\com\cropdeal\farmer\filter\JwtAuthFilter.java" (
    echo   ✓ JWT filter exists
) else (
    echo   ✗ JWT filter missing
)

echo Farmer Service Security Auto-configuration:
findstr /C:"SecurityAutoConfiguration" farmer-service\src\main\resources\application.yml >nul
if %errorlevel% equ 0 (
    echo   ✗ Security auto-configuration is EXCLUDED (BAD!)
) else (
    echo   ✓ Security auto-configuration is ENABLED (GOOD!)
)
echo.

echo 2. Testing with curl (if available)...
echo.
echo Note: You need to test with Postman or curl:
echo.
echo Step 1: Get a token
echo   POST http://localhost:8080/api/auth/login
echo   Body: {"email":"test@example.com","password":"password123"}
echo.
echo Step 2: Test without token (should fail with 401)
echo   GET http://localhost:8080/api/farmers
echo.
echo Step 3: Test with token (should succeed with 200)
echo   GET http://localhost:8080/api/farmers
echo   Header: Authorization: Bearer <your-token>
echo.
echo 3. Common issues to check:
echo.
echo   a) Make sure services are RESTARTED after changes
echo   b) Check service logs for authentication messages
echo   c) Verify JWT secret is same in all services
echo   d) Check if requests are going through API Gateway (port 8080)
echo.
echo 4. Quick build test:
echo.
call mvn clean compile -pl farmer-service -q
if %errorlevel% equ 0 (
    echo   ✓ Farmer service compiles successfully
) else (
    echo   ✗ Farmer service compilation failed
    echo   Check for missing dependencies or syntax errors
)
echo.
echo ============================================
echo IMPORTANT: Services must be RESTARTED!
echo ============================================
echo.
echo Run services in this order:
echo 1. eureka-server
echo 2. auth-service
echo 3. api-gateway
echo 4. farmer-service
echo 5. dealer-service
echo 6. transaction-service
echo 7. admin-service
echo.
pause