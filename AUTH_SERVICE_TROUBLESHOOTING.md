# AUTH SERVICE TROUBLESHOOTING CHECKLIST

## Prerequisites Check

### 1. MySQL Database
- [ ] MySQL is running on localhost:3306
- [ ] Username: root
- [ ] Password: Praneeth@123
- [ ] Database 'authdb' exists (or will be auto-created)

**To verify MySQL:**
```bash
mysql -u root -p
# Enter password: Praneeth@123
# Should connect successfully
```

### 2. Eureka Server
- [ ] Eureka Server is running on port 8761
- [ ] Open: http://localhost:8761
- [ ] Should show Eureka dashboard

**To start Eureka:**
```bash
cd c:\Users\saiprane\project
mvn -pl eureka-server spring-boot:run
```

### 3. Java & Maven
- [ ] Java 17+ installed
- [ ] Maven installed
- [ ] JAVA_HOME environment variable set

**To verify:**
```bash
java -version
mvn -version
```

---

## Auth Service Startup Steps

### Step 1: Clean Build
```bash
cd c:\Users\saiprane\project
mvn -pl auth-service clean install -DskipTests
```

**Expected output:**
```
[INFO] BUILD SUCCESS
```

### Step 2: Run Auth Service
```bash
mvn -pl auth-service spring-boot:run
```

**Expected output:**
```
Started AuthServiceApplication in X.XXX seconds
Registering with Eureka
Tomcat started on port(s): 8085
```

### Step 3: Verify
Open: http://localhost:8085/swagger-ui.html

Should load WITHOUT asking for authentication.

---

## Common Issues & Solutions

### Issue 1: "Connection refused" or "Cannot connect to MySQL"
**Solution:**
- Check MySQL is running
- Verify credentials: root / Praneeth@123
- Check port 3306 is open

### Issue 2: "Port 8085 already in use"
**Solution:**
```powershell
# Kill process on port 8085
Get-NetTCPConnection -LocalPort 8085 | Stop-Process -Force
```

### Issue 3: "Cannot register with Eureka"
**Solution:**
- Make sure Eureka Server is running on port 8761
- Check: http://localhost:8761

### Issue 4: "Build fails"
**Solution:**
```bash
# Clear Maven cache
mvn clean
# Rebuild
mvn -pl auth-service clean install -DskipTests
```

### Issue 5: "Swagger page shows 'Unauthorized'"
**Solution:**
- This means SecurityConfig is not allowing public access
- Check SecurityConfig.java has permitAll() for /swagger-ui/**

---

## Quick Diagnostic Script

Run this to test Auth Service:
```powershell
cd c:\Users\saiprane\project
.\TEST_AUTH_SERVICE.ps1
```

---

## Manual Step-by-Step

1. **Open Terminal 1 - Start Eureka:**
```bash
cd c:\Users\saiprane\project
mvn -pl eureka-server spring-boot:run
```
Wait for: "Started EurekaServerApplication"

2. **Open Terminal 2 - Start Auth Service:**
```bash
cd c:\Users\saiprane\project
mvn -pl auth-service spring-boot:run
```
Wait for: "Started AuthServiceApplication"

3. **Open Browser:**
```
http://localhost:8085/swagger-ui.html
```

Should load without auth!

---

## If Still Not Working

1. Check logs in: `c:\Users\saiprane\project\logs\auth-service.log`
2. Look for error messages
3. Share the error message for diagnosis

---

## Ports Reference

| Service | Port | Status |
|---------|------|--------|
| Eureka | 8761 | Must be running first |
| Auth | 8085 | Should start after Eureka |
| Farmer | 8081 | Depends on Auth |
| Dealer | 8082 | Depends on Auth |
| Transaction | 8083 | Depends on Auth |
| Admin | 8084 | Depends on Auth |

---

## Next Steps

Once Auth Service is running:
1. Test login endpoint
2. Get JWT token
3. Use token in other services
4. Start remaining services

