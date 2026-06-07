# Crop Deal Microservices - API Reference Guide

## API Base URL
```
Local: http://localhost:8080/api
Production: https://api.cropdeal.com/api
```

## Authentication
All endpoints except login/register require a valid JWT token in the Authorization header.

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## Auth Service Endpoints

### 1. Register User
```
POST /auth/register
Content-Type: application/json

Request Body:
{
  "email": "farmer@example.com",
  "password": "SecurePassword123!",
  "role": "FARMER"
}

Response: 201 Created
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "farmer@example.com",
  "role": "FARMER",
  "createdAt": "2024-05-07T10:30:00Z"
}

Error: 409 Conflict
{
  "status": 409,
  "error": "Email already registered"
}
```

### 2. Login
```
POST /auth/login
Content-Type: application/json

Request Body:
{
  "email": "farmer@example.com",
  "password": "SecurePassword123!"
}

Response: 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "expiresIn": 86400,
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "farmer@example.com",
  "role": "FARMER"
}

Error: 401 Unauthorized
{
  "status": 401,
  "error": "Invalid email or password"
}
```

### 3. Validate Token
```
POST /auth/validate
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}

Response: 200 OK
{
  "valid": true,
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "farmer@example.com",
  "role": "FARMER",
  "expiresAt": "2024-05-08T10:30:00Z"
}

Error: 401 Unauthorized
{
  "status": 401,
  "error": "Token is invalid or expired"
}
```

---

## Farmer Service Endpoints

### 1. Create Farmer Profile
```
POST /farmers
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "name": "Rajesh Kumar",
  "location": "Punjab",
  "contactNumber": "+91-9876543210"
}

Response: 201 Created
{
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Rajesh Kumar",
  "location": "Punjab",
  "contactNumber": "+91-9876543210",
  "rating": 0.0,
  "createdAt": "2024-05-07T10:30:00Z"
}
```

### 2. Get Farmer Profile
```
GET /farmers/{farmerId}
Authorization: Bearer <token>

Response: 200 OK
{
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Rajesh Kumar",
  "location": "Punjab",
  "contactNumber": "+91-9876543210",
  "rating": 4.5,
  "createdAt": "2024-05-07T10:30:00Z"
}
```

### 3. Update Farmer Profile
```
PUT /farmers/{farmerId}
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "name": "Rajesh Kumar Singh",
  "location": "Punjabi Bagh, Delhi",
  "contactNumber": "+91-9876543211"
}

Response: 200 OK
{
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "name": "Rajesh Kumar Singh",
  "location": "Punjabi Bagh, Delhi",
  "contactNumber": "+91-9876543211",
  "rating": 4.5,
  "updatedAt": "2024-05-07T11:00:00Z"
}
```

### 4. List Farmers (Search & Filter)
```
GET /farmers?location=Punjab&rating=4&search=Rajesh&page=0&size=20
Authorization: Bearer <token>

Query Parameters:
  - location: Filter by location (optional)
  - rating: Minimum rating (optional, 0-5)
  - search: Search by name (optional)
  - page: Page number (default: 0)
  - size: Results per page (default: 20, max: 100)

Response: 200 OK
{
  "content": [
    {
      "farmerId": "660e8400-e29b-41d4-a716-446655440001",
      "name": "Rajesh Kumar",
      "location": "Punjab",
      "rating": 4.5,
      "cropCount": 5
    },
    {
      "farmerId": "660e8400-e29b-41d4-a716-446655440002",
      "name": "Rajesh Singh",
      "location": "Punjab",
      "rating": 4.2,
      "cropCount": 3
    }
  ],
  "totalElements": 2,
  "totalPages": 1,
  "currentPage": 0,
  "size": 20
}
```

### 5. Publish Crop Listing
```
POST /crops
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "cropName": "Basmati Rice",
  "type": "RICE",
  "pricePerUnit": 45.50,
  "quantity": 1000,
  "unit": "KG"
}

Response: 201 Created
{
  "cropId": "770e8400-e29b-41d4-a716-446655440003",
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "cropName": "Basmati Rice",
  "type": "RICE",
  "pricePerUnit": 45.50,
  "quantity": 1000,
  "unit": "KG",
  "listingDate": "2024-05-07T10:30:00Z"
}
```

### 6. Get Crop Details
```
GET /crops/{cropId}
Authorization: Bearer <token>

Response: 200 OK
{
  "cropId": "770e8400-e29b-41d4-a716-446655440003",
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "farmerName": "Rajesh Kumar",
  "cropName": "Basmati Rice",
  "type": "RICE",
  "pricePerUnit": 45.50,
  "quantity": 1000,
  "unit": "KG",
  "listingDate": "2024-05-07T10:30:00Z",
  "availableQuantity": 850
}
```

### 7. List Crops (Search & Filter)
```
GET /crops?type=RICE&minPrice=40&maxPrice=50&location=Punjab&page=0&size=20
Authorization: Bearer <token>

Query Parameters:
  - type: Crop type filter (optional)
  - minPrice: Minimum price per unit (optional)
  - maxPrice: Maximum price per unit (optional)
  - location: Farmer location filter (optional)
  - page: Page number (default: 0)
  - size: Results per page (default: 20)

Response: 200 OK
{
  "content": [
    {
      "cropId": "770e8400-e29b-41d4-a716-446655440003",
      "cropName": "Basmati Rice",
      "type": "RICE",
      "pricePerUnit": 45.50,
      "quantity": 1000,
      "farmerName": "Rajesh Kumar",
      "location": "Punjab"
    }
  ],
  "totalElements": 15,
  "totalPages": 1,
  "currentPage": 0
}
```

### 8. Update Crop Listing
```
PUT /crops/{cropId}
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "pricePerUnit": 46.00,
  "quantity": 950
}

Response: 200 OK
{
  "cropId": "770e8400-e29b-41d4-a716-446655440003",
  "pricePerUnit": 46.00,
  "quantity": 950,
  "updatedAt": "2024-05-07T11:00:00Z"
}
```

---

## Dealer Service Endpoints

### 1. Create Dealer Profile
```
POST /dealers
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "companyName": "Grain Traders Inc.",
  "location": "Delhi",
  "contactNumber": "+91-8765432109"
}

Response: 201 Created
{
  "dealerId": "880e8400-e29b-41d4-a716-446655440004",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "companyName": "Grain Traders Inc.",
  "location": "Delhi",
  "contactNumber": "+91-8765432109",
  "rating": 0.0,
  "createdAt": "2024-05-07T10:30:00Z"
}
```

### 2. Get Dealer Profile
```
GET /dealers/{dealerId}
Authorization: Bearer <token>

Response: 200 OK
{
  "dealerId": "880e8400-e29b-41d4-a716-446655440004",
  "companyName": "Grain Traders Inc.",
  "location": "Delhi",
  "rating": 4.3,
  "subscriptionCount": 5,
  "subscriptions": [
    {
      "subscriptionId": "990e8400-e29b-41d4-a716-446655440005",
      "cropType": "RICE",
      "minPrice": 40,
      "maxPrice": 50
    }
  ]
}
```

### 3. Update Dealer Profile
```
PUT /dealers/{dealerId}
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "companyName": "Grain Traders Ltd.",
  "location": "Delhi NCR"
}

Response: 200 OK
{
  "dealerId": "880e8400-e29b-41d4-a716-446655440004",
  "companyName": "Grain Traders Ltd.",
  "location": "Delhi NCR",
  "updatedAt": "2024-05-07T11:00:00Z"
}
```

### 4. List Dealers
```
GET /dealers?location=Delhi&rating=4&page=0&size=20
Authorization: Bearer <token>

Query Parameters:
  - location: Filter by location (optional)
  - rating: Minimum rating (optional)
  - page: Page number (default: 0)
  - size: Results per page (default: 20)

Response: 200 OK
{
  "content": [
    {
      "dealerId": "880e8400-e29b-41d4-a716-446655440004",
      "companyName": "Grain Traders Inc.",
      "location": "Delhi",
      "rating": 4.3
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "currentPage": 0
}
```

### 5. Subscribe to Crop Type
```
POST /dealers/{dealerId}/subscribe
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "cropType": "RICE",
  "minPrice": 40,
  "maxPrice": 50
}

Response: 201 Created
{
  "subscriptionId": "990e8400-e29b-41d4-a716-446655440005",
  "dealerId": "880e8400-e29b-41d4-a716-446655440004",
  "cropType": "RICE",
  "minPrice": 40,
  "maxPrice": 50,
  "subscribedDate": "2024-05-07T10:30:00Z",
  "status": "ACTIVE"
}
```

### 6. View Subscriptions
```
GET /dealers/{dealerId}/subscriptions
Authorization: Bearer <token>

Response: 200 OK
{
  "subscriptions": [
    {
      "subscriptionId": "990e8400-e29b-41d4-a716-446655440005",
      "cropType": "RICE",
      "minPrice": 40,
      "maxPrice": 50,
      "subscribedDate": "2024-05-07T10:30:00Z",
      "matchingCrops": 15
    }
  ],
  "totalSubscriptions": 1
}
```

### 7. Unsubscribe from Crop Type
```
DELETE /dealers/{dealerId}/subscriptions/{cropType}
Authorization: Bearer <token>

Response: 204 No Content
```

---

## Transaction Service Endpoints

### 1. Create Payment
```
POST /payments
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "dealerId": "880e8400-e29b-41d4-a716-446655440004",
  "amount": 45000.00,
  "description": "Purchase of 1000 KG Basmati Rice",
  "cropType": "RICE"
}

Response: 201 Created
{
  "paymentId": "aa0e8400-e29b-41d4-a716-446655440006",
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "dealerId": "880e8400-e29b-41d4-a716-446655440004",
  "amount": 45000.00,
  "status": "PENDING",
  "paymentDate": "2024-05-07T10:30:00Z",
  "receiptNumber": "REC-2024-0001",
  "invoiceNumber": "INV-2024-0001"
}

Side Effects:
- Payment record created
- Receipt generated
- Invoice generated
- PaymentEvent published to RabbitMQ
```

### 2. Get Payment Details
```
GET /payments/{paymentId}
Authorization: Bearer <token>

Response: 200 OK
{
  "paymentId": "aa0e8400-e29b-41d4-a716-446655440006",
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "dealerId": "880e8400-e29b-41d4-a716-446655440004",
  "amount": 45000.00,
  "status": "COMPLETED",
  "paymentDate": "2024-05-07T10:30:00Z",
  "receipt": {
    "receiptNumber": "REC-2024-0001",
    "receiptDate": "2024-05-07T10:30:00Z",
    "amount": 45000.00
  },
  "invoice": {
    "invoiceNumber": "INV-2024-0001",
    "invoiceDate": "2024-05-07T10:30:00Z",
    "amount": 45000.00,
    "dueDate": "2024-05-14T10:30:00Z"
  }
}
```

### 3. List Payments
```
GET /payments?status=COMPLETED&fromDate=2024-05-01&toDate=2024-05-31&page=0&size=20
Authorization: Bearer <token>

Query Parameters:
  - status: PENDING, COMPLETED, FAILED (optional)
  - fromDate: Start date in ISO format (optional)
  - toDate: End date in ISO format (optional)
  - page: Page number (default: 0)
  - size: Results per page (default: 20)

Response: 200 OK
{
  "content": [
    {
      "paymentId": "aa0e8400-e29b-41d4-a716-446655440006",
      "farmerName": "Rajesh Kumar",
      "dealerName": "Grain Traders Inc.",
      "amount": 45000.00,
      "status": "COMPLETED",
      "paymentDate": "2024-05-07T10:30:00Z"
    }
  ],
  "totalElements": 25,
  "totalPages": 2,
  "currentPage": 0
}
```

### 4. Get Farmer Receipts
```
GET /payments/receipts/farmer/{farmerId}?page=0&size=20
Authorization: Bearer <token>

Query Parameters:
  - page: Page number (default: 0)
  - size: Results per page (default: 20)

Response: 200 OK
{
  "content": [
    {
      "receiptId": "bb0e8400-e29b-41d4-a716-446655440007",
      "receiptNumber": "REC-2024-0001",
      "paymentId": "aa0e8400-e29b-41d4-a716-446655440006",
      "amount": 45000.00,
      "receiptDate": "2024-05-07T10:30:00Z",
      "dealerName": "Grain Traders Inc."
    }
  ],
  "totalElements": 12,
  "totalPages": 1,
  "currentPage": 0,
  "totalAmount": 540000.00
}
```

### 5. Get Dealer Invoices
```
GET /payments/invoices/dealer/{dealerId}?page=0&size=20
Authorization: Bearer <token>

Query Parameters:
  - page: Page number (default: 0)
  - size: Results per page (default: 20)

Response: 200 OK
{
  "content": [
    {
      "invoiceId": "cc0e8400-e29b-41d4-a716-446655440008",
      "invoiceNumber": "INV-2024-0001",
      "paymentId": "aa0e8400-e29b-41d4-a716-446655440006",
      "amount": 45000.00,
      "invoiceDate": "2024-05-07T10:30:00Z",
      "dueDate": "2024-05-14T10:30:00Z",
      "status": "DUE",
      "farmerName": "Rajesh Kumar"
    }
  ],
  "totalElements": 8,
  "totalPages": 1,
  "currentPage": 0,
  "totalAmount": 360000.00
}
```

### 6. Get Payment Event History
```
GET /payments/{paymentId}/events
Authorization: Bearer <token>

Response: 200 OK
{
  "paymentId": "aa0e8400-e29b-41d4-a716-446655440006",
  "events": [
    {
      "eventId": "dd0e8400-e29b-41d4-a716-446655440009",
      "eventType": "PaymentCreated",
      "timestamp": "2024-05-07T10:30:00Z",
      "data": {
        "amount": 45000.00,
        "farmerId": "660e8400-e29b-41d4-a716-446655440001"
      }
    },
    {
      "eventId": "ee0e8400-e29b-41d4-a716-446655440010",
      "eventType": "ReceiptGenerated",
      "timestamp": "2024-05-07T10:30:01Z",
      "data": {
        "receiptNumber": "REC-2024-0001"
      }
    },
    {
      "eventId": "ff0e8400-e29b-41d4-a716-446655440011",
      "eventType": "InvoiceGenerated",
      "timestamp": "2024-05-07T10:30:02Z",
      "data": {
        "invoiceNumber": "INV-2024-0001"
      }
    }
  ]
}
```

---

## Admin Service Endpoints

### 1. Add Rating for Dealer
```
POST /admin/ratings
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "dealerId": "880e8400-e29b-41d4-a716-446655440004",
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "stars": 5,
  "review": "Excellent service, timely payment, professional behavior"
}

Response: 201 Created
{
  "ratingId": "11e8400-e29b-41d4-a716-446655440012",
  "dealerId": "880e8400-e29b-41d4-a716-446655440004",
  "farmerId": "660e8400-e29b-41d4-a716-446655440001",
  "stars": 5,
  "review": "Excellent service...",
  "createdAt": "2024-05-07T10:30:00Z"
}
```

### 2. Get Dealer Ratings
```
GET /admin/ratings/dealer/{dealerId}?page=0&size=20
Authorization: Bearer <token>

Query Parameters:
  - page: Page number (default: 0)
  - size: Results per page (default: 20)

Response: 200 OK
{
  "dealerId": "880e8400-e29b-41d4-a716-446655440004",
  "dealerName": "Grain Traders Inc.",
  "averageRating": 4.5,
  "totalRatings": 8,
  "ratingDistribution": {
    "5": 5,
    "4": 2,
    "3": 1,
    "2": 0,
    "1": 0
  },
  "ratings": [
    {
      "ratingId": "11e8400-e29b-41d4-a716-446655440012",
      "farmerName": "Rajesh Kumar",
      "stars": 5,
      "review": "Excellent service...",
      "createdAt": "2024-05-07T10:30:00Z"
    }
  ]
}
```

### 3. List All Ratings
```
GET /admin/ratings?dealerId=&minStars=4&maxStars=5&page=0&size=20
Authorization: Bearer <token>

Query Parameters:
  - dealerId: Filter by dealer (optional)
  - minStars: Minimum rating (optional)
  - maxStars: Maximum rating (optional)
  - page: Page number (default: 0)
  - size: Results per page (default: 20)

Response: 200 OK
{
  "content": [
    {
      "ratingId": "11e8400-e29b-41d4-a716-446655440012",
      "dealerName": "Grain Traders Inc.",
      "farmerName": "Rajesh Kumar",
      "stars": 5,
      "review": "Excellent service...",
      "createdAt": "2024-05-07T10:30:00Z"
    }
  ],
  "totalElements": 35,
  "totalPages": 2,
  "currentPage": 0
}
```

### 4. Create Report
```
POST /admin/reports
Content-Type: application/json
Authorization: Bearer <token>

Request Body:
{
  "reportType": "SALES",
  "fromDate": "2024-05-01",
  "toDate": "2024-05-31"
}

Response: 202 Accepted
{
  "reportId": "12e8400-e29b-41d4-a716-446655440013",
  "reportType": "SALES",
  "status": "GENERATING",
  "fromDate": "2024-05-01",
  "toDate": "2024-05-31",
  "createdAt": "2024-05-07T10:30:00Z",
  "estimatedCompletionTime": "5 minutes"
}
```

### 5. List Reports
```
GET /admin/reports?reportType=SALES&status=COMPLETED&page=0&size=20
Authorization: Bearer <token>

Query Parameters:
  - reportType: SALES, DEALERS, FARMERS, ANALYTICS (optional)
  - status: GENERATING, COMPLETED, FAILED (optional)
  - page: Page number (default: 0)
  - size: Results per page (default: 20)

Response: 200 OK
{
  "content": [
    {
      "reportId": "12e8400-e29b-41d4-a716-446655440013",
      "reportType": "SALES",
      "status": "COMPLETED",
      "fromDate": "2024-05-01",
      "toDate": "2024-05-31",
      "createdAt": "2024-05-07T10:30:00Z",
      "downloadUrl": "/admin/reports/12e8400-e29b-41d4-a716-446655440013/download"
    }
  ],
  "totalElements": 5,
  "totalPages": 1
}
```

### 6. Get Report Details
```
GET /admin/reports/{reportId}
Authorization: Bearer <token>

Response: 200 OK
{
  "reportId": "12e8400-e29b-41d4-a716-446655440013",
  "reportType": "SALES",
  "status": "COMPLETED",
  "fromDate": "2024-05-01",
  "toDate": "2024-05-31",
  "createdAt": "2024-05-07T10:30:00Z",
  "completedAt": "2024-05-07T10:35:00Z",
  "data": {
    "totalTransactions": 156,
    "totalAmount": 2500000.00,
    "averageTransactionAmount": 16025.64,
    "topDealers": [...],
    "topFarmers": [...],
    "cropWiseSales": [...]
  }
}
```

---

## Global Response Patterns

### Success Response
```json
{
  "data": { /* resource data */ },
  "timestamp": "2024-05-07T10:30:00Z",
  "status": 200
}
```

### Error Response
```json
{
  "timestamp": "2024-05-07T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid input: Email is required",
  "path": "/api/auth/register",
  "trace_id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

### Pagination Response
```json
{
  "content": [ /* array of results */ ],
  "pageable": {
    "page": 0,
    "size": 20,
    "totalElements": 156,
    "totalPages": 8
  },
  "hasMore": true,
  "lastPage": false
}
```

---

## HTTP Status Codes
| Code | Meaning | Common Causes |
|------|---------|--------------|
| 200 | OK | Successful GET/PUT |
| 201 | Created | Resource created |
| 204 | No Content | Successful DELETE |
| 400 | Bad Request | Invalid input |
| 401 | Unauthorized | Missing/invalid token |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Resource not found |
| 409 | Conflict | Duplicate resource |
| 422 | Unprocessable Entity | Validation error |
| 429 | Too Many Requests | Rate limit exceeded |
| 500 | Internal Server Error | Server error |
| 503 | Service Unavailable | Service down |

---

## Rate Limiting (Future)
```
X-RateLimit-Limit: 1000
X-RateLimit-Remaining: 999
X-RateLimit-Reset: 1620090600
```

---

## SDKs & Client Libraries
- **JavaScript/TypeScript:** [Crop Deal SDK](https://github.com/cropdeal/sdk-js)
- **Python:** [Crop Deal Python Client](https://pypi.org/cropdeal-sdk/)
- **Java:** [Crop Deal Java SDK](https://github.com/cropdeal/sdk-java)

---

**API Version:** 1.0  
**Last Updated:** May 2024  
**Maintained By:** Architecture Team

