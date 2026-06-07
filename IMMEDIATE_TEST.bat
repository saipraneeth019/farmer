@echo off
echo ============================================
echo IMMEDIATE TEST - IS AUTHENTICATION WORKING?
echo ============================================
echo.

echo Test 1: Try to access farmers WITHOUT token
echo curl -X GET http://localhost:8080/api/farmers
echo.
echo If you get 200 OK (not 401), authentication is STILL broken.
echo.
echo Test 2: Try to register a farmer (should work now)
echo curl -X POST http://localhost:8080/api/farmers ^
echo   -H "Content-Type: application/json" ^
echo   -d "{\"name\":\"Test Farmer\",\"email\":\"test@example.com\",\"password\":\"test123\",\"location\":\"Testville\"}"
echo.
echo If this works, farmers list won't be empty anymore.
echo.
echo ============================================
echo QUICK FIX FOR EMPTY FARMERS:
echo ============================================
echo.
echo 1. Register a farmer using the command above
echo 2. Check farmers list: curl -X GET http://localhost:8080/api/farmers
echo 3. Should now show the farmer you registered
echo.
echo ============================================
echo IF AUTHENTICATION IS STILL BROKEN:
echo ============================================
echo.
echo 1. Delete ALL target directories:
echo    rmdir /s /q farmer-service\target
echo    rmdir /s /q dealer-service\target
echo    rmdir /s /q transaction-service\target
echo    rmdir /s /q admin-service\target
echo    rmdir /s /q auth-service\target
echo    rmdir /s /q api-gateway\target
echo.
echo 2. Rebuild: mvn clean compile
echo.
echo 3. RESTART all services
echo.
pause