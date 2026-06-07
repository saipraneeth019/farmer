@echo off
start "dealer-service" cmd /k "cd /d c:\Users\saiprane\project && apache-maven-3.9.9\bin\mvn.cmd -pl dealer-service spring-boot:run"
start "transaction-service" cmd /k "cd /d c:\Users\saiprane\project && apache-maven-3.9.9\bin\mvn.cmd -pl transaction-service spring-boot:run"
start "admin-service" cmd /k "cd /d c:\Users\saiprane\project && apache-maven-3.9.9\bin\mvn.cmd -pl admin-service spring-boot:run"
