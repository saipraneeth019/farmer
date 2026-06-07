@echo off
echo Starting all CropDeal Microservices...
start "auth-service" cmd /k "cd /d c:\Users\saiprane\project && apache-maven-3.9.9\bin\mvn.cmd -pl auth-service spring-boot:run"
timeout /t 10 /nobreak
start "api-gateway" cmd /k "cd /d c:\Users\saiprane\project && apache-maven-3.9.9\bin\mvn.cmd -pl api-gateway spring-boot:run"
timeout /t 5 /nobreak
start "farmer-service" cmd /k "cd /d c:\Users\saiprane\project && apache-maven-3.9.9\bin\mvn.cmd -pl farmer-service spring-boot:run"
timeout /t 5 /nobreak
start "dealer-service" cmd /k "cd /d c:\Users\saiprane\project && apache-maven-3.9.9\bin\mvn.cmd -pl dealer-service spring-boot:run"
timeout /t 5 /nobreak
start "transaction-service" cmd /k "cd /d c:\Users\saiprane\project && apache-maven-3.9.9\bin\mvn.cmd -pl transaction-service spring-boot:run"
timeout /t 5 /nobreak
start "admin-service" cmd /k "cd /d c:\Users\saiprane\project && apache-maven-3.9.9\bin\mvn.cmd -pl admin-service spring-boot:run"
echo All services started!
