# Postman Authentication Guide for Crop Deal Microservices

## **Changes Made:**
All services now require JWT authentication when accessed through Postman or any API client.

## **Authentication Flow:**

### **Step 1: Register a User**
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
    "email": "farmer@example.com",
    "password": "password123",
    "role": "FARMER"
}
```

### **Step 2: Login to Get JWT Token**
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
    "email": "farmer@example.com",
    "password": "password123"
}
```

**Response:**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJmYXJtZXJAZXhhbXBsZS5jb20iLCJyb2xlIjoiRkFSTUVSIiwiaWF0IjoxNzM0NjQwMDAwLCJleHAiOjE3MzQ3MjY0MDB9.xxxxxx"
}
```

### **Step 3: Use Token in All Requests**

Add this header to **ALL** requests (except auth endpoints):
```
Authorization: Bearer <your-token-here>
```

## **Protected Endpoints:**

### **Farmer Service:**
- `GET /api/farmers` - List farmers
- `POST /api/farmers` - Create farmer profile
- `POST /api/crops` - Publish crop listing
- `GET /api/crops` - List crops

### **Dealer Service:**
- `GET /api/dealers` - List dealers
- `POST /api/dealers` - Create dealer profile
- `POST /api/dealers/{id}/subscribe` - Subscribe to crop type

### **Transaction Service:**
- `POST /api/payments` - Record payment
- `GET /api/payments` - List payments
- `GET /api/payments/receipts/farmer/{id}` - Farmer receipts
- `GET /api/payments/invoices/dealer/{id}` - Dealer invoices

### **Admin Service:**
- `POST /api/admin/ratings` - Add dealer rating
- `GET /api/admin/ratings/dealer/{id}` - View dealer ratings
- `POST /api/admin/reports` - Create report
- `GET /api/admin/reports` - Filter reports

## **Public Endpoints (No Auth Required):**

### **Auth Service:**
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/validate`
- `GET /api/auth/users`

### **Swagger UI:**
- `http://localhost:8081/swagger-ui.html` (farmer-service)
- `http://localhost:8082/swagger-ui.html` (dealer-service)
- `http://localhost:8083/swagger-ui.html` (transaction-service)
- `http://localhost:8084/swagger-ui.html` (admin-service)
- `http://localhost:8085/swagger-ui.html` (auth-service)

## **Testing Authentication:**

### **Test 1: Without Token (Should Fail)**
```
GET http://localhost:8080/api/farmers
```
**Expected:** 401 Unauthorized

### **Test 2: With Invalid Token (Should Fail)**
```
GET http://localhost:8080/api/farmers
Authorization: Bearer invalid-token-here
```
**Expected:** 401 Unauthorized

### **Test 3: With Valid Token (Should Succeed)**
```
GET http://localhost:8080/api/farmers
Authorization: Bearer <valid-token-from-login>
```
**Expected:** 200 OK with farmer list

## **Role-Based Access:**

The JWT token contains the user's role. Services can check roles if needed:
- `FARMER` - Can access farmer-specific endpoints
- `DEALER` - Can access dealer-specific endpoints
- `ADMIN` - Can access admin endpoints

## **Troubleshooting:**

1. **401 Unauthorized:**
   - Check if token is expired (tokens last 24 hours)
   - Verify token format: `Bearer <token>`
   - Make sure you're logged in and have a valid token

2. **Service Not Starting:**
   - Check if JWT secret is configured in all services
   - Verify JWT dependencies are in pom.xml files

3. **Database Issues:**
   - Make sure MySQL is running on localhost:3306
   - Check database credentials in application.yml files

## **Quick Start Script for Postman:**

1. **Create Environment Variables in Postman:**
   - `base_url`: `http://localhost:8080`
   - `token`: (leave empty, will be set after login)

2. **Create Collection with these requests:**
   - Register User
   - Login (sets `token` variable)
   - Test Protected Endpoints (uses `{{token}}`)

3. **Use Pre-request Script for Login:**
```javascript
pm.sendRequest({
    url: pm.variables.get("base_url") + "/api/auth/login",
    method: 'POST',
    header: {
        'Content-Type': 'application/json'
    },
    body: {
        mode: 'raw',
        raw: JSON.stringify({
            email: "test@example.com",
            password: "password123"
        })
    }
}, function (err, res) {
    if (err) {
        console.error(err);
    } else {
        var token = res.json().token;
        pm.variables.set("token", token);
        pm.request.headers.add({
            key: 'Authorization',
            value: 'Bearer ' + token
        });
    }
});
```