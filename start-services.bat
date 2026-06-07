@echo off
set MVN=c:\Users\saiprane\project\apache-maven-3.9.9\bin\mvn.cmd
set BASE=c:\Users\saiprane\project

echo Starting Eureka Server...
start "eureka-server" cmd /k "cd /d %BASE% && %MVN% -pl eureka-server spring-boot:run"
timeout /t 15 /nobreak

echo Starting Auth Service...
start "auth-service" cmd /k "cd /d %BASE% && %MVN% -pl auth-service spring-boot:run"
timeout /t 15 /nobreak

echo Starting API Gateway...
start "api-gateway" cmd /k "cd /d %BASE% && %MVN% -pl api-gateway spring-boot:run"
timeout /t 10 /nobreak

echo Starting Farmer Service...
start "farmer-service" cmd /k "cd /d %BASE% && %MVN% -pl farmer-service spring-boot:run"
timeout /t 10 /nobreak

echo Starting Dealer Service...
start "dealer-service" cmd /k "cd /d %BASE% && %MVN% -pl dealer-service spring-boot:run"
timeout /t 10 /nobreak

echo Starting Transaction Service...
start "transaction-service" cmd /k "cd /d %BASE% && %MVN% -pl transaction-service spring-boot:run"
timeout /t 10 /nobreak

echo Starting Admin Service...
start "admin-service" cmd /k "cd /d %BASE% && %MVN% -pl admin-service spring-boot:run"

echo.
echo All services started!
echo.
echo Eureka Dashboard : http://localhost:8761
echo API Gateway      : http://localhost:8080
echo Auth Service     : http://localhost:8085/swagger-ui.html
echo Farmer Service   : http://localhost:8081/swagger-ui.html
echo Dealer Service   : http://localhost:8082/swagger-ui.html
echo Transaction Svc  : http://localhost:8083/swagger-ui.html
echo Admin Service    : http://localhost:8084/swagger-ui.html
echo.
echo Admin Login: admin@cropdeal.com / admin@123
pause