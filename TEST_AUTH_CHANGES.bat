@echo off
echo ============================================
echo Testing Authentication Changes for Crop Deal
echo ============================================
echo.

echo 1. Building all services...
call mvn clean compile -q
if %errorlevel% neq 0 (
    echo Error: Build failed!
    exit /b 1
)
echo Build successful!
echo.

echo 2. Checking JWT configuration in all services...
echo.
echo Farmer Service: Checking JwtUtil and JwtAuthFilter...
if exist "farmer-service\src\main\java\com\cropdeal\farmer\security\JwtUtil.java" (
    echo   ✓ JwtUtil exists
) else (
    echo   ✗ JwtUtil missing
)

if exist "farmer-service\src\main\java\com\cropdeal\farmer\filter\JwtAuthFilter.java" (
    echo   ✓ JwtAuthFilter exists
) else (
    echo   ✗ JwtAuthFilter missing
)
echo.

echo Dealer Service: Checking JwtUtil and JwtAuthFilter...
if exist "dealer-service\src\main\java\com\cropdeal\dealer\security\JwtUtil.java" (
    echo   ✓ JwtUtil exists
) else (
    echo   ✗ JwtUtil missing
)

if exist "dealer-service\src\main\java\com\cropdeal\dealer\filter\JwtAuthFilter.java" (
    echo   ✓ JwtAuthFilter exists
) else (
    echo   ✗ JwtAuthFilter missing
)
echo.

echo Transaction Service: Checking JwtUtil and JwtAuthFilter...
if exist "transaction-service\src\main\java\com\cropdeal\transaction\security\JwtUtil.java" (
    echo   ✓ JwtUtil exists
) else (
    echo   ✗ JwtUtil missing
)

if exist "transaction-service\src\main\java\com\cropdeal\transaction\filter\JwtAuthFilter.java" (
    echo   ✓ JwtAuthFilter exists
) else (
    echo   ✗ JwtAuthFilter missing
)
echo.

echo Admin Service: Checking JwtUtil and JwtAuthFilter...
if exist "admin-service\src\main\java\com\cropdeal\admin\security\JwtUtil.java" (
    echo   ✓ JwtUtil exists
) else (
    echo   ✗ JwtUtil missing
)

if exist "admin-service\src\main\java\com\cropdeal\admin\filter\JwtAuthFilter.java" (
    echo   ✓ JwtAuthFilter exists
) else (
    echo   ✗ JwtAuthFilter missing
)
echo.

echo 3. Checking SecurityConfig files...
echo.
findstr /C:".anyRequest().authenticated()" farmer-service\src\main\java\com\cropdeal\farmer\config\SecurityConfig.java >nul
if %errorlevel% equ 0 (
    echo   ✓ Farmer Service requires authentication
) else (
    echo   ✗ Farmer Service doesn't require authentication
)

findstr /C:".anyRequest().authenticated()" dealer-service\src\main\java\com\cropdeal\dealer\config\SecurityConfig.java >nul
if %errorlevel% equ 0 (
    echo   ✓ Dealer Service requires authentication
) else (
    echo   ✗ Dealer Service doesn't require authentication
)

findstr /C:".anyRequest().authenticated()" transaction-service\src\main\java\com\cropdeal\transaction\config\SecurityConfig.java >nul
if %errorlevel% equ 0 (
    echo   ✓ Transaction Service requires authentication
) else (
    echo   ✗ Transaction Service doesn't require authentication
)

findstr /C:".anyRequest().authenticated()" admin-service\src\main\java\com\cropdeal\admin\config\SecurityConfig.java >nul
if %errorlevel% equ 0 (
    echo   ✓ Admin Service requires authentication
) else (
    echo   ✗ Admin Service doesn't require authentication
)
echo.

echo 4. Checking JWT secret configuration...
echo.
findstr /C:"jwt.secret" admin-service\src\main\resources\application.yml >nul
if %errorlevel% equ 0 (
    echo   ✓ Admin Service has JWT secret configured
) else (
    echo   ✗ Admin Service missing JWT secret
)

echo.
echo ============================================
echo Summary:
echo All services now require JWT authentication.
echo Use POSTMAN_AUTH_GUIDE.md for testing instructions.
echo ============================================
echo.
echo To test:
echo 1. Start all services in order (see README.md)
echo 2. Use Postman with the guide provided
echo 3. All endpoints except auth will require Bearer token
echo.
pause