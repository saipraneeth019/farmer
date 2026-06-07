# Troubleshooting Authentication Issues

## **Problem: Services not asking for token**

## **Solution Steps:**

### **1. RESTART ALL SERVICES**
The most common issue: Services need to be **restarted** after configuration changes.
```bash
# Stop all services first, then start in order:
# 1. eureka-server
# 2. auth-service
# 3. api-gateway
# 4. farmer-service
# 5. dealer-service
# 6. transaction-service
# 7. admin-service
```

### **2. Verify Configuration Changes:**

**Check these files were updated:**
- ✅ `farmer-service/src/main/resources/application.yml` - Removed `SecurityAutoConfiguration` exclusion
- ✅ `dealer-service/src/main/resources/application.yml` - Removed `SecurityAutoConfiguration` exclusion  
- ✅ `transaction-service/src/main/resources/application.yml` - Removed `SecurityAutoConfiguration` exclusion
- ✅ All SecurityConfig files have `.anyRequest().authenticated()`

### **3. Test Through API Gateway (Port 8080)**
**IMPORTANT:** All requests must go through the API Gateway:
- ❌ **Wrong:** `http://localhost:8081/api/farmers` (direct to farmer-service)
- ✅ **Correct:** `http://localhost:8080/api/farmers` (through gateway)

### **4. Test Authentication Flow:**

**Step 1: Register a user**
```bash
POST http://localhost:8080/api/auth/register
{
    "email": "test@example.com",
    "password": "password123",
    "role": "FARMER"
}
```

**Step 2: Login to get token**
```bash
POST http://localhost:8080/api/auth/login
{
    "email": "test@example.com",
    "password": "password123"
}
# Response contains JWT token
```

**Step 3: Test protected endpoint WITHOUT token**
```bash
GET http://localhost:8080/api/farmers
# Should return: 401 Unauthorized
```

**Step 4: Test protected endpoint WITH token**
```bash
GET http://localhost:8080/api/farmers
Authorization: Bearer <your-token-here>
# Should return: 200 OK with data
```

### **5. Check Service Logs:**
Look for these log messages in each service's log file:

**When authentication fails:**
```
Missing or invalid Authorization header for request: /api/farmers
JWT validation failed: ...
```

**When authentication succeeds:**
```
Authenticated user: test@example.com with role: FARMER for request: /api/farmers
```

### **6. Common Issues:**

**Issue 1:** Testing on wrong port
- **Fix:** Always use port 8080 (API Gateway)

**Issue 2:** Services not restarted
- **Fix:** Stop and restart all services

**Issue 3:** JWT secret mismatch
- **Fix:** Verify all services have same `jwt.secret` in application.yml

**Issue 4:** Missing JWT dependencies
- **Fix:** Check pom.xml files have jjwt dependencies

**Issue 5:** Security auto-configuration excluded
- **Fix:** Removed `SecurityAutoConfiguration` exclusion from application.yml

### **7. Quick Verification Script:**
Run: `TEST_AUTH_WORKING.bat`

### **8. If Still Not Working:**

**Check these manually:**
1. Open farmer-service logs: `farmer-service/logs/farmer-service.log`
2. Look for JWT filter messages
3. Test with Postman using the guide in `POSTMAN_AUTH_GUIDE.md`

**Test direct service access (should fail):**
```bash
# Direct access to farmer-service should require authentication
GET http://localhost:8081/api/farmers
# Should return 401 Unauthorized
```

**Test gateway access:**
```bash
# Gateway access should also require authentication
GET http://localhost:8080/api/farmers
# Should return 401 Unauthorized
```

### **9. Final Check:**
Make sure you're seeing **401 Unauthorized** when accessing protected endpoints without a token. If you're getting 200 OK or other responses, authentication is not working.