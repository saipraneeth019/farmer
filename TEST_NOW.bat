@echo off
echo ============================================
echo TEST AUTHENTICATION NOW
echo ============================================
echo.

echo IMPORTANT: Are you testing through API Gateway?
echo.
echo WRONG WAY (will bypass gateway authentication):
echo   http://localhost:8081/api/farmers
echo   http://localhost:8082/api/dealers
echo   http://localhost:8083/api/payments
echo   http://localhost:8084/api/admin
echo.
echo CORRECT WAY (through gateway with JWT filter):
echo   http://localhost:8080/api/farmers
echo   http://localhost:8080/api/dealers
echo   http://localhost:8080/api/payments
echo   http://localhost:8080/api/admin
echo.

echo Checking current configuration...
echo.

echo 1. Checking if SecurityConfig has authentication entry point...
findstr /C:"authenticationEntryPoint" farmer-service\src\main\java\com\cropdeal\farmer\config\SecurityConfig.java >nul
if %errorlevel% equ 0 (
    echo   ✓ Farmer Service has authentication entry point
) else (
    echo   ✗ Farmer Service missing authentication entry point
)

echo 2. Checking if SecurityAutoConfiguration is excluded...
findstr /C:"SecurityAutoConfiguration" farmer-service\src\main\resources\application.yml >nul
if %errorlevel% equ 0 (
    echo   ✗ Security is DISABLED (BAD!)
) else (
    echo   ✓ Security is ENABLED (GOOD!)
)

echo 3. Checking JWT filter implementation...
findstr /C:"response.getWriter().write" farmer-service\src\main\java\com\cropdeal\farmer\filter\JwtAuthFilter.java >nul
if %errorlevel% equ 0 (
    echo   ✓ JWT filter writes error messages
) else (
    echo   ✗ JWT filter doesn't write error messages
)

echo.
echo ============================================
echo TEST INSTRUCTIONS:
echo ============================================
echo.
echo Step 1: RESTART all services (MANDATORY)
echo.
echo Step 2: Test through API Gateway (port 8080):
echo   curl -X GET http://localhost:8080/api/farmers
echo   Expected: 401 Unauthorized with message
echo.
echo Step 3: If still getting 200 OK:
echo   1. Check service logs for errors
echo   2. Make sure you're using port 8080
echo   3. Services must be RESTARTED after changes
echo.
echo Step 4: Direct service test (should also fail):
echo   curl -X GET http://localhost:8081/api/farmers
echo   Expected: 401 Unauthorized
echo.
echo ============================================
echo QUICK DIAGNOSTIC:
echo ============================================
echo.
echo Run this to see if services are running:
netstat -an | find ":808"
echo.
echo If you see ports 8081-8085 but NOT 8080, API Gateway is not running!
echo.
pause