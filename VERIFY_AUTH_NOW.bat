@echo off
echo ============================================
echo VERIFY AUTHENTICATION IS WORKING
echo ============================================
echo.

echo 1. Test WITHOUT token (should get 401):
echo    curl -X GET http://localhost:8080/api/farmers
echo    Expected: 401 Unauthorized
echo.

echo 2. Test public endpoint (should work):
echo    curl -X GET http://localhost:8080/api/test/public
echo    Expected: "This is a public endpoint..."
echo.

echo 3. Test protected endpoint (should get 401):
echo    curl -X GET http://localhost:8080/api/test/protected
echo    Expected: 401 Unauthorized
echo.

echo ============================================
echo IF YOU STILL GET 200 OK WITHOUT TOKEN:
echo ============================================
echo.
echo Services are NOT using the fixed configuration!
echo.
echo SOLUTION: Delete target directories and rebuild:
echo.
echo mvn clean compile
echo.
echo THEN restart all services in order.
echo.
pause