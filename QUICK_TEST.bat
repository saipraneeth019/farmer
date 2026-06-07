@echo off
echo ============================================
echo QUICK AUTHENTICATION TEST
echo ============================================
echo.

echo After restarting services, test these endpoints:
echo.
echo 1. Test PUBLIC endpoint (should work):
echo    curl -X GET http://localhost:8080/api/test/public
echo    Expected: "This is a public endpoint (should work without auth)"
echo.
echo 2. Test PROTECTED endpoint WITHOUT token (should fail):
echo    curl -X GET http://localhost:8080/api/test/protected
echo    Expected: 401 Unauthorized with message
echo.
echo 3. Test AUTH-CHECK endpoint WITHOUT token (should fail):
echo    curl -X GET http://localhost:8080/api/test/auth-check
echo    Expected: 401 Unauthorized or "NOT AUTHENTICATED"
echo.
echo 4. Test existing endpoint WITHOUT token (should fail):
echo    curl -X GET http://localhost:8080/api/farmers
echo    Expected: 401 Unauthorized
echo.
echo ============================================
echo IF YOU GET 200 OK ON PROTECTED ENDPOINTS:
echo ============================================
echo.
echo 1. Services are NOT restarted
echo 2. You're testing on wrong port (not 8080)
echo 3. Security is still disabled
echo.
echo ============================================
echo TO FIX:
echo ============================================
echo.
echo 1. STOP all services
echo 2. START in correct order:
echo    - eureka-server
echo    - auth-service
echo    - api-gateway
echo    - farmer-service
echo    - dealer-service
echo    - transaction-service
echo    - admin-service
echo 3. Wait 30 seconds for services to register
echo 4. Test again with above commands
echo.
pause