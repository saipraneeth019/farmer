# API Examples with JWT Authentication

## Complete Workflow Examples

### 1. User Registration

**Request:**
```http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "email": "farmer@example.com",
  "password": "SecurePass@123",
  "role": "FARMER"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "email": "farmer@example.com",
  "role": "FARMER",
  "createdAt": "2026-05-10T10:30:00Z"
}
```

---

### 2. User Login (Get JWT Token)

**Request:**
```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "farmer@example.com",
  "password": "SecurePass@123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJmYXJtZXJAZXhhbXBsZS5jb20iLCJyb2xlIjoiRkFSTUVSIiwiaWF0IjoxNjg5Nzc2NDAwLCJleHAiOjE2ODk4NjI4MDB9.abc123xyz",
  "type": "Bearer",
  "expiresIn": 86400000
}
```

**Token Decoded:**
```json
{
  "sub": "farmer@example.com",
  "role": "FARMER",
  "iat": 1689776400,
  "exp": 1689862800
}
```

---

### 3. Validate Token

**Request:**
```http
POST http://localhost:8080/api/auth/validate
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJmYXJtZXJAZXhhbXBsZS5jb20iLCJyb2xlIjoiRkFSTUVSIiwiaWF0IjoxNjg5Nzc2NDAwLCJleHAiOjE2ODk4NjI4MDB9.abc123xyz
```

**Response (200 OK):**
```json
{
  "valid": true,
  "email": "farmer@example.com",
  "role": "FARMER",
  "expiresAt": "2026-05-11T10:30:00Z"
}
```

---

## Farmer Service Examples

### 4. Register Farmer Profile

**Request:**
```http
POST http://localhost:8080/api/farmers
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "name": "John Farmer",
  "email": "john@farm.com",
  "location": "Punjab",
  "phone": "9876543210",
  "farmSize": 50
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "name": "John Farmer",
  "email": "john@farm.com",
  "location": "Punjab",
  "phone": "9876543210",
  "farmSize": 50,
  "createdAt": "2026-05-10T10:35:00Z"
}
```

---

### 5. Get All Farmers (Public)

**Request:**
```http
GET http://localhost:8080/api/farmers
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "John Farmer",
    "email": "john@farm.com",
    "location": "Punjab",
    "phone": "9876543210",
    "farmSize": 50
  },
  {
    "id": 2,
    "name": "Jane Farmer",
    "email": "jane@farm.com",
    "location": "Haryana",
    "phone": "9876543211",
    "farmSize": 75
  }
]
```

---

### 6. Update Farmer Profile

**Request:**
```http
PUT http://localhost:8080/api/farmers/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "name": "John Farmer Updated",
  "location": "Punjab",
  "phone": "9876543210",
  "farmSize": 60
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "John Farmer Updated",
  "email": "john@farm.com",
  "location": "Punjab",
  "phone": "9876543210",
  "farmSize": 60,
  "updatedAt": "2026-05-10T11:00:00Z"
}
```

---

### 7. Publish Crop Listing

**Request:**
```http
POST http://localhost:8080/api/crops
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "farmerId": 1,
  "cropName": "Wheat",
  "quantity": 1000,
  "unit": "kg",
  "pricePerUnit": 50,
  "description": "High quality wheat from Punjab",
  "harvestDate": "2026-06-15"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "farmerId": 1,
  "cropName": "Wheat",
  "quantity": 1000,
  "unit": "kg",
  "pricePerUnit": 50,
  "description": "High quality wheat from Punjab",
  "harvestDate": "2026-06-15",
  "status": "AVAILABLE",
  "createdAt": "2026-05-10T11:05:00Z"
}
```

---

### 8. Get All Crops (Public)

**Request:**
```http
GET http://localhost:8080/api/crops
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "farmerId": 1,
    "farmerName": "John Farmer",
    "cropName": "Wheat",
    "quantity": 1000,
    "unit": "kg",
    "pricePerUnit": 50,
    "description": "High quality wheat from Punjab",
    "harvestDate": "2026-06-15",
    "status": "AVAILABLE"
  },
  {
    "id": 2,
    "farmerId": 2,
    "farmerName": "Jane Farmer",
    "cropName": "Rice",
    "quantity": 500,
    "unit": "kg",
    "pricePerUnit": 60,
    "description": "Premium basmati rice",
    "harvestDate": "2026-07-01",
    "status": "AVAILABLE"
  }
]
```

---

### 9. Update Crop Listing

**Request:**
```http
PUT http://localhost:8080/api/crops/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "cropName": "Wheat",
  "quantity": 1200,
  "unit": "kg",
  "pricePerUnit": 55,
  "description": "Premium quality wheat from Punjab"
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "farmerId": 1,
  "cropName": "Wheat",
  "quantity": 1200,
  "unit": "kg",
  "pricePerUnit": 55,
  "description": "Premium quality wheat from Punjab",
  "harvestDate": "2026-06-15",
  "status": "AVAILABLE",
  "updatedAt": "2026-05-10T11:10:00Z"
}
```

---

## Dealer Service Examples

### 10. Register Dealer Profile

**Request:**
```http
POST http://localhost:8080/api/dealers
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "name": "ABC Dealers",
  "email": "abc@dealers.com",
  "location": "Delhi",
  "phone": "9876543210",
  "licenseNumber": "LIC123456"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "name": "ABC Dealers",
  "email": "abc@dealers.com",
  "location": "Delhi",
  "phone": "9876543210",
  "licenseNumber": "LIC123456",
  "createdAt": "2026-05-10T11:15:00Z"
}
```

---

### 11. Get All Dealers (Public)

**Request:**
```http
GET http://localhost:8080/api/dealers
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "ABC Dealers",
    "email": "abc@dealers.com",
    "location": "Delhi",
    "phone": "9876543210",
    "licenseNumber": "LIC123456"
  },
  {
    "id": 2,
    "name": "XYZ Traders",
    "email": "xyz@traders.com",
    "location": "Mumbai",
    "phone": "9876543211",
    "licenseNumber": "LIC789012"
  }
]
```

---

### 12. Update Dealer Profile

**Request:**
```http
PUT http://localhost:8080/api/dealers/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "name": "ABC Dealers Updated",
  "location": "Delhi",
  "phone": "9876543210",
  "licenseNumber": "LIC123456"
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "ABC Dealers Updated",
  "email": "abc@dealers.com",
  "location": "Delhi",
  "phone": "9876543210",
  "licenseNumber": "LIC123456",
  "updatedAt": "2026-05-10T11:20:00Z"
}
```

---

### 13. Subscribe to Crop Type

**Request:**
```http
POST http://localhost:8080/api/dealers/1/subscribe
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "cropType": "Wheat"
}
```

**Response (200 OK):**
```json
{
  "dealerId": 1,
  "dealerName": "ABC Dealers",
  "cropType": "Wheat",
  "subscribedAt": "2026-05-10T11:25:00Z"
}
```

---

## Transaction Service Examples

### 14. Record Payment

**Request:**
```http
POST http://localhost:8080/api/payments
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "farmerId": 1,
  "dealerId": 1,
  "cropId": 1,
  "quantity": 100,
  "pricePerUnit": 50,
  "totalAmount": 5000,
  "paymentMethod": "BANK_TRANSFER"
}
```

**Response (201 Created):**
```json
{
  "paymentId": 1,
  "farmerId": 1,
  "dealerId": 1,
  "cropId": 1,
  "quantity": 100,
  "pricePerUnit": 50,
  "totalAmount": 5000,
  "paymentMethod": "BANK_TRANSFER",
  "status": "COMPLETED",
  "transactionDate": "2026-05-10T11:30:00Z",
  "receipt": {
    "receiptId": "RCP001",
    "farmerId": 1,
    "amount": 5000,
    "date": "2026-05-10T11:30:00Z"
  },
  "invoice": {
    "invoiceId": "INV001",
    "dealerId": 1,
    "amount": 5000,
    "date": "2026-05-10T11:30:00Z"
  }
}
```

---

### 15. Get All Payments

**Request:**
```http
GET http://localhost:8080/api/payments
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response (200 OK):**
```json
[
  {
    "paymentId": 1,
    "farmerId": 1,
    "dealerId": 1,
    "cropId": 1,
    "quantity": 100,
    "pricePerUnit": 50,
    "totalAmount": 5000,
    "paymentMethod": "BANK_TRANSFER",
    "status": "COMPLETED",
    "transactionDate": "2026-05-10T11:30:00Z"
  }
]
```

---

### 16. Get Farmer Receipts

**Request:**
```http
GET http://localhost:8080/api/payments/receipts/farmer/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response (200 OK):**
```json
[
  {
    "receiptId": "RCP001",
    "farmerId": 1,
    "farmerName": "John Farmer",
    "amount": 5000,
    "paymentMethod": "BANK_TRANSFER",
    "date": "2026-05-10T11:30:00Z",
    "status": "RECEIVED"
  }
]
```

---

### 17. Get Dealer Invoices

**Request:**
```http
GET http://localhost:8080/api/payments/invoices/dealer/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response (200 OK):**
```json
[
  {
    "invoiceId": "INV001",
    "dealerId": 1,
    "dealerName": "ABC Dealers",
    "amount": 5000,
    "paymentMethod": "BANK_TRANSFER",
    "date": "2026-05-10T11:30:00Z",
    "status": "PAID"
  }
]
```

---

## Admin Service Examples

### 18. Add Dealer Rating

**Request:**
```http
POST http://localhost:8080/api/admin/ratings
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "dealerId": 1,
  "rating": 4.5,
  "review": "Great service and quality products"
}
```

**Response (201 Created):**
```json
{
  "ratingId": 1,
  "dealerId": 1,
  "dealerName": "ABC Dealers",
  "rating": 4.5,
  "review": "Great service and quality products",
  "createdAt": "2026-05-10T11:35:00Z"
}
```

---

### 19. Get All Ratings

**Request:**
```http
GET http://localhost:8080/api/admin/ratings
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response (200 OK):**
```json
[
  {
    "ratingId": 1,
    "dealerId": 1,
    "dealerName": "ABC Dealers",
    "rating": 4.5,
    "review": "Great service and quality products",
    "createdAt": "2026-05-10T11:35:00Z"
  }
]
```

---

### 20. Get Dealer Ratings

**Request:**
```http
GET http://localhost:8080/api/admin/ratings/dealer/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response (200 OK):**
```json
{
  "dealerId": 1,
  "dealerName": "ABC Dealers",
  "averageRating": 4.5,
  "totalRatings": 1,
  "ratings": [
    {
      "ratingId": 1,
      "rating": 4.5,
      "review": "Great service and quality products",
      "createdAt": "2026-05-10T11:35:00Z"
    }
  ]
}
```

---

### 21. Create Report

**Request:**
```http
POST http://localhost:8080/api/admin/reports
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "title": "Monthly Sales Report",
  "description": "Sales report for May 2026",
  "reportType": "SALES",
  "startDate": "2026-05-01",
  "endDate": "2026-05-31"
}
```

**Response (201 Created):**
```json
{
  "reportId": 1,
  "title": "Monthly Sales Report",
  "description": "Sales report for May 2026",
  "reportType": "SALES",
  "startDate": "2026-05-01",
  "endDate": "2026-05-31",
  "createdAt": "2026-05-10T11:40:00Z",
  "status": "GENERATED"
}
```

---

### 22. Get All Reports

**Request:**
```http
GET http://localhost:8080/api/admin/reports
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response (200 OK):**
```json
[
  {
    "reportId": 1,
    "title": "Monthly Sales Report",
    "description": "Sales report for May 2026",
    "reportType": "SALES",
    "startDate": "2026-05-01",
    "endDate": "2026-05-31",
    "createdAt": "2026-05-10T11:40:00Z",
    "status": "GENERATED"
  }
]
```

---

## Error Response Examples

### 401 Unauthorized (Missing Token)

**Request:**
```http
POST http://localhost:8080/api/farmers
Content-Type: application/json

{
  "name": "John Farmer"
}
```

**Response (401 Unauthorized):**
```json
{
  "error": "Unauthorized",
  "message": "Missing or invalid JWT token",
  "timestamp": "2026-05-10T11:45:00Z"
}
```

---

### 401 Unauthorized (Invalid Token)

**Request:**
```http
POST http://localhost:8080/api/farmers
Authorization: Bearer invalid.token.here
Content-Type: application/json

{
  "name": "John Farmer"
}
```

**Response (401 Unauthorized):**
```json
{
  "error": "Unauthorized",
  "message": "Invalid JWT token signature",
  "timestamp": "2026-05-10T11:45:00Z"
}
```

---

### 403 Forbidden (Expired Token)

**Request:**
```http
POST http://localhost:8080/api/farmers
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHAiOjE2ODk3NzY0MDB9.expired
Content-Type: application/json

{
  "name": "John Farmer"
}
```

**Response (403 Forbidden):**
```json
{
  "error": "Forbidden",
  "message": "JWT token has expired",
  "timestamp": "2026-05-10T11:45:00Z"
}
```

---

### 403 Forbidden (Insufficient Permissions)

**Request:**
```http
POST http://localhost:8080/api/admin/ratings
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "dealerId": 1,
  "rating": 4.5,
  "review": "Great service"
}
```

**Response (403 Forbidden):**
```json
{
  "error": "Forbidden",
  "message": "User role FARMER is not authorized for this endpoint. Required role: ADMIN",
  "timestamp": "2026-05-10T11:45:00Z"
}
```

---

### 400 Bad Request (Validation Error)

**Request:**
```http
POST http://localhost:8080/api/farmers
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "name": "",
  "email": "invalid-email",
  "phone": "123"
}
```

**Response (400 Bad Request):**
```json
{
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "name",
      "message": "Name cannot be empty"
    },
    {
      "field": "email",
      "message": "Invalid email format"
    },
    {
      "field": "phone",
      "message": "Phone must be 10 digits"
    }
  ],
  "timestamp": "2026-05-10T11:45:00Z"
}
```

---

### 404 Not Found

**Request:**
```http
GET http://localhost:8080/api/farmers/999
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response (404 Not Found):**
```json
{
  "error": "Not Found",
  "message": "Farmer with ID 999 not found",
  "timestamp": "2026-05-10T11:45:00Z"
}
```

---

### 500 Internal Server Error

**Request:**
```http
POST http://localhost:8080/api/farmers
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "name": "John Farmer",
  "email": "john@farm.com",
  "location": "Punjab",
  "phone": "9876543210"
}
```

**Response (500 Internal Server Error):**
```json
{
  "error": "Internal Server Error",
  "message": "An unexpected error occurred while processing your request",
  "timestamp": "2026-05-10T11:45:00Z"
}
```

---

## cURL Command Examples

### Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "farmer@example.com",
    "password": "SecurePass@123",
    "role": "FARMER"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "farmer@example.com",
    "password": "SecurePass@123"
  }'
```

### Register Farmer (with JWT)
```bash
curl -X POST http://localhost:8080/api/farmers \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Farmer",
    "email": "john@farm.com",
    "location": "Punjab",
    "phone": "9876543210",
    "farmSize": 50
  }'
```

### Get All Farmers (Public)
```bash
curl -X GET http://localhost:8080/api/farmers
```

### Publish Crop (with JWT)
```bash
curl -X POST http://localhost:8080/api/crops \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "farmerId": 1,
    "cropName": "Wheat",
    "quantity": 1000,
    "unit": "kg",
    "pricePerUnit": 50,
    "description": "High quality wheat",
    "harvestDate": "2026-06-15"
  }'
```

---

## Summary

✅ All endpoints support JWT Bearer token authentication

✅ Public endpoints don't require JWT (registration, login, browsing)

✅ Protected endpoints require valid JWT token

✅ Admin endpoints require JWT + ADMIN role

✅ Token expiration: 24 hours

✅ Error responses include detailed messages

✅ All examples use API Gateway (port 8080)
