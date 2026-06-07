# API REQUEST BODIES - CROP DEAL MICROSERVICES

---

## **1. AUTH SERVICE - REQUEST BODIES**

### **Register User**
```json
POST /api/auth/register

{
  "email": "farmer1@gmail.com",
  "password": "pass123",
  "role": "FARMER"
}
```

### **Login User**
```json
POST /api/auth/login

{
  "email": "farmer1@gmail.com",
  "password": "pass123"
}
```

### **Validate Token**
```json
POST /api/auth/validate

{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

---

## **2. FARMER SERVICE - REQUEST BODIES**

### **Create Farmer Profile**
```json
POST /api/farmers

{
  "name": "Ravi Kumar",
  "email": "farmer1@gmail.com",
  "phone": "9876543210",
  "location": "Hyderabad",
  "cropType": "Tomato",
  "accountNumber": "ACC001"
}
```

### **Update Farmer Profile**
```json
PUT /api/farmers/1

{
  "name": "Ravi Kumar Updated",
  "email": "farmer1@gmail.com",
  "phone": "9876543210",
  "location": "Bangalore",
  "cropType": "Wheat",
  "accountNumber": "ACC001"
}
```

### **Publish Crop Listing**
```json
POST /api/crops

{
  "cropName": "Tomato",
  "cropCategory": "Vegetable",
  "quantity": 100.0,
  "unit": "kg",
  "location": "Hyderabad",
  "status": "AVAILABLE",
  "farmerId": 1
}
```

### **Update Crop Listing**
```json
PUT /api/crops/1

{
  "cropName": "Tomato",
  "cropCategory": "Vegetable",
  "quantity": 150.0,
  "unit": "kg",
  "location": "Bangalore",
  "status": "AVAILABLE"
}
```

---

## **3. DEALER SERVICE - REQUEST BODIES**

### **Create Dealer Profile**
```json
POST /api/dealers

{
  "name": "Suresh Traders",
  "email": "dealer1@gmail.com",
  "phone": "8888888888",
  "location": "Chennai",
  "subscribedCropType": "Tomato",
  "accountNumber": "ACC002"
}
```

### **Update Dealer Profile**
```json
PUT /api/dealers/1

{
  "name": "Suresh Traders Updated",
  "phone": "8888888888",
  "location": "Mumbai",
  "subscribedCropType": "Wheat",
  "accountNumber": "ACC002",
  "active": true
}
```

---

## **4. TRANSACTION SERVICE - REQUEST BODIES**

### **Create Payment (Auto-generates Receipt & Invoice)**
```json
POST /api/payments

{
  "farmerId": 1,
  "farmerName": "Ravi Kumar",
  "dealerId": 1,
  "dealerName": "Suresh Traders",
  "cropType": "Tomato",
  "quantity": 100.0,
  "amount": 5000.00
}
```

### **Alternative Payment Body (Minimal)**
```json
POST /api/payments

{
  "farmerId": 1,
  "dealerId": 1,
  "cropType": "Tomato",
  "quantity": 100.0,
  "amount": 5000.00
}
```

### **Payment with Payment Method**
```json
POST /api/payments

{
  "farmerId": 1,
  "farmerName": "Ravi Kumar",
  "dealerId": 1,
  "dealerName": "Suresh Traders",
  "cropType": "Tomato",
  "quantity": 100.0,
  "amount": 5000.00,
  "paymentMethod": "BANK_TRANSFER",
  "description": "Payment for Tomato crop"
}
```

---

## **5. ADMIN SERVICE - REQUEST BODIES**

### **Create Report**
```json
POST /api/admin/reports

{
  "orderNumber": "ORD001",
  "type": "SALES",
  "reportDate": "2026-05-11",
  "generatedBy": "admin@cropdeal.com",
  "summary": "Monthly sales report for May 2026"
}
```

### **Create Report - Inventory Type**
```json
POST /api/admin/reports

{
  "orderNumber": "INV001",
  "type": "INVENTORY",
  "reportDate": "2026-05-11",
  "generatedBy": "admin@cropdeal.com",
  "summary": "Current inventory status"
}
```

### **Create Report - Revenue Type**
```json
POST /api/admin/reports

{
  "orderNumber": "REV001",
  "type": "REVENUE",
  "reportDate": "2026-05-11",
  "generatedBy": "admin@cropdeal.com",
  "summary": "Monthly revenue report"
}
```

### **Add Dealer Rating**
```json
POST /api/admin/ratings

{
  "dealerId": 1,
  "farmerId": 1,
  "rating": 5,
  "review": "Excellent dealer, very professional and reliable"
}
```

### **Add Dealer Rating - 4 Stars**
```json
POST /api/admin/ratings

{
  "dealerId": 1,
  "farmerId": 2,
  "rating": 4,
  "review": "Good dealer, fast payment processing"
}
```

### **Add Dealer Rating - 3 Stars**
```json
POST /api/admin/ratings

{
  "dealerId": 2,
  "farmerId": 1,
  "rating": 3,
  "review": "Average service, needs improvement"
}
```

### **Update Report**
```json
PUT /api/admin/reports/1

{
  "orderNumber": "ORD001",
  "type": "SALES",
  "reportDate": "2026-05-11",
  "generatedBy": "admin@cropdeal.com",
  "summary": "Updated monthly sales report for May 2026"
}
```

### **Update Rating**
```json
PUT /api/admin/ratings/1

{
  "dealerId": 1,
  "farmerId": 1,
  "rating": 4,
  "review": "Good dealer, but delivery was late"
}
```

---

## **COMPLETE WORKFLOW BODIES**

### **Workflow 1: Register and Login**

**Step 1: Register Farmer**
```json
POST /api/auth/register

{
  "email": "farmer1@gmail.com",
  "password": "pass123",
  "role": "FARMER"
}
```

**Step 2: Register Dealer**
```json
POST /api/auth/register

{
  "email": "dealer1@gmail.com",
  "password": "pass123",
  "role": "DEALER"
}
```

**Step 3: Login Farmer**
```json
POST /api/auth/login

{
  "email": "farmer1@gmail.com",
  "password": "pass123"
}
```

**Step 4: Login Dealer**
```json
POST /api/auth/login

{
  "email": "dealer1@gmail.com",
  "password": "pass123"
}
```

**Step 5: Login Admin**
```json
POST /api/auth/login

{
  "email": "admin@cropdeal.com",
  "password": "admin@123"
}
```

---

### **Workflow 2: Farmer Operations**

**Step 1: Create Farmer Profile**
```json
POST /api/farmers

{
  "name": "Ravi Kumar",
  "email": "farmer1@gmail.com",
  "phone": "9876543210",
  "location": "Hyderabad",
  "cropType": "Tomato",
  "accountNumber": "ACC001"
}
```

**Step 2: Publish Crop Listing**
```json
POST /api/crops

{
  "cropName": "Tomato",
  "cropCategory": "Vegetable",
  "quantity": 100.0,
  "unit": "kg",
  "location": "Hyderabad",
  "status": "AVAILABLE",
  "farmerId": 1
}
```

**Step 3: Update Crop Quantity**
```json
PUT /api/crops/1

{
  "cropName": "Tomato",
  "cropCategory": "Vegetable",
  "quantity": 80.0,
  "unit": "kg",
  "location": "Hyderabad",
  "status": "AVAILABLE"
}
```

---

### **Workflow 3: Dealer Operations**

**Step 1: Create Dealer Profile**
```json
POST /api/dealers

{
  "name": "Suresh Traders",
  "email": "dealer1@gmail.com",
  "phone": "8888888888",
  "location": "Chennai",
  "subscribedCropType": "Tomato",
  "accountNumber": "ACC002"
}
```

**Step 2: Subscribe to Another Crop Type**
```
POST /api/dealers/1/subscribe?cropType=Wheat
(No body needed)
```

**Step 3: Update Dealer Profile**
```json
PUT /api/dealers/1

{
  "name": "Suresh Traders Updated",
  "phone": "8888888888",
  "location": "Mumbai",
  "subscribedCropType": "Wheat",
  "accountNumber": "ACC002",
  "active": true
}
```

---

### **Workflow 4: Payment & Transactions**

**Step 1: Create Payment**
```json
POST /api/payments

{
  "farmerId": 1,
  "farmerName": "Ravi Kumar",
  "dealerId": 1,
  "dealerName": "Suresh Traders",
  "cropType": "Tomato",
  "quantity": 100.0,
  "amount": 5000.00
}
```

**Step 2: Get Farmer Receipts**
```
GET /api/payments/receipts/farmer/1
(No body needed)
```

**Step 3: Get Dealer Invoices**
```
GET /api/payments/invoices/dealer/1
(No body needed)
```

---

### **Workflow 5: Admin Operations**

**Step 1: Create Sales Report**
```json
POST /api/admin/reports

{
  "orderNumber": "ORD001",
  "type": "SALES",
  "reportDate": "2026-05-11",
  "generatedBy": "admin@cropdeal.com",
  "summary": "Monthly sales report for May 2026"
}
```

**Step 2: Add Dealer Rating**
```json
POST /api/admin/ratings

{
  "dealerId": 1,
  "farmerId": 1,
  "rating": 5,
  "review": "Excellent dealer, very professional and reliable"
}
```

**Step 3: Create Inventory Report**
```json
POST /api/admin/reports

{
  "orderNumber": "INV001",
  "type": "INVENTORY",
  "reportDate": "2026-05-11",
  "generatedBy": "admin@cropdeal.com",
  "summary": "Current inventory status"
}
```

---

## **MULTIPLE FARMERS EXAMPLE**

### **Farmer 1**
```json
POST /api/farmers

{
  "name": "Ravi Kumar",
  "email": "farmer1@gmail.com",
  "phone": "9876543210",
  "location": "Hyderabad",
  "cropType": "Tomato",
  "accountNumber": "ACC001"
}
```

### **Farmer 2**
```json
POST /api/farmers

{
  "name": "Priya Singh",
  "email": "farmer2@gmail.com",
  "phone": "9876543211",
  "location": "Bangalore",
  "cropType": "Wheat",
  "accountNumber": "ACC003"
}
```

### **Farmer 3**
```json
POST /api/farmers

{
  "name": "Rajesh Patel",
  "email": "farmer3@gmail.com",
  "phone": "9876543212",
  "location": "Mumbai",
  "cropType": "Rice",
  "accountNumber": "ACC004"
}
```

---

## **MULTIPLE DEALERS EXAMPLE**

### **Dealer 1**
```json
POST /api/dealers

{
  "name": "Suresh Traders",
  "email": "dealer1@gmail.com",
  "phone": "8888888888",
  "location": "Chennai",
  "subscribedCropType": "Tomato",
  "accountNumber": "ACC002"
}
```

### **Dealer 2**
```json
POST /api/dealers

{
  "name": "Sharma Traders",
  "email": "dealer2@gmail.com",
  "phone": "8888888889",
  "location": "Delhi",
  "subscribedCropType": "Wheat",
  "accountNumber": "ACC005"
}
```

### **Dealer 3**
```json
POST /api/dealers

{
  "name": "Patel Enterprises",
  "email": "dealer3@gmail.com",
  "phone": "8888888890",
  "location": "Kolkata",
  "subscribedCropType": "Rice",
  "accountNumber": "ACC006"
}
```

---

## **MULTIPLE PAYMENTS EXAMPLE**

### **Payment 1: Farmer 1 to Dealer 1**
```json
POST /api/payments

{
  "farmerId": 1,
  "farmerName": "Ravi Kumar",
  "dealerId": 1,
  "dealerName": "Suresh Traders",
  "cropType": "Tomato",
  "quantity": 100.0,
  "amount": 5000.00
}
```

### **Payment 2: Farmer 2 to Dealer 2**
```json
POST /api/payments

{
  "farmerId": 2,
  "farmerName": "Priya Singh",
  "dealerId": 2,
  "dealerName": "Sharma Traders",
  "cropType": "Wheat",
  "quantity": 200.0,
  "amount": 8000.00
}
```

### **Payment 3: Farmer 3 to Dealer 3**
```json
POST /api/payments

{
  "farmerId": 3,
  "farmerName": "Rajesh Patel",
  "dealerId": 3,
  "dealerName": "Patel Enterprises",
  "cropType": "Rice",
  "quantity": 150.0,
  "amount": 6000.00
}
```

---

## **MULTIPLE RATINGS EXAMPLE**

### **Rating 1: 5 Stars**
```json
POST /api/admin/ratings

{
  "dealerId": 1,
  "farmerId": 1,
  "rating": 5,
  "review": "Excellent dealer, very professional and reliable"
}
```

### **Rating 2: 4 Stars**
```json
POST /api/admin/ratings

{
  "dealerId": 1,
  "farmerId": 2,
  "rating": 4,
  "review": "Good dealer, fast payment processing"
}
```

### **Rating 3: 3 Stars**
```json
POST /api/admin/ratings

{
  "dealerId": 2,
  "farmerId": 1,
  "rating": 3,
  "review": "Average service, needs improvement"
}
```

---

## **MULTIPLE REPORTS EXAMPLE**

### **Report 1: Sales Report**
```json
POST /api/admin/reports

{
  "orderNumber": "ORD001",
  "type": "SALES",
  "reportDate": "2026-05-11",
  "generatedBy": "admin@cropdeal.com",
  "summary": "Monthly sales report for May 2026"
}
```

### **Report 2: Inventory Report**
```json
POST /api/admin/reports

{
  "orderNumber": "INV001",
  "type": "INVENTORY",
  "reportDate": "2026-05-11",
  "generatedBy": "admin@cropdeal.com",
  "summary": "Current inventory status"
}
```

### **Report 3: Revenue Report**
```json
POST /api/admin/reports

{
  "orderNumber": "REV001",
  "type": "REVENUE",
  "reportDate": "2026-05-11",
  "generatedBy": "admin@cropdeal.com",
  "summary": "Monthly revenue report"
}
```

---

## **QUERY PARAMETERS (GET REQUESTS)**

### **Get Farmers by Crop Type**
```
GET /api/farmers?cropType=Tomato
```

### **Get Farmers by Location**
```
GET /api/farmers?location=Hyderabad
```

### **Get Crops by Status**
```
GET /api/crops?status=AVAILABLE
```

### **Get Crops by Category**
```
GET /api/crops?cropCategory=Vegetable
```

### **Get Dealers by Location**
```
GET /api/dealers?location=Chennai
```

### **Get Reports by Type**
```
GET /api/admin/reports?type=SALES
```

### **Get Reports by Date Range**
```
GET /api/admin/reports?from=2026-01-01&to=2026-12-31
```

---

## **PATH PARAMETERS (GET/PUT/DELETE REQUESTS)**

### **Get Farmer by ID**
```
GET /api/farmers/1
```

### **Update Farmer**
```
PUT /api/farmers/1
(with body)
```

### **Delete Farmer**
```
DELETE /api/farmers/1
```

### **Get Crop by ID**
```
GET /api/crops/1
```

### **Get Dealer by ID**
```
GET /api/dealers/1
```

### **Get Payment by ID**
```
GET /api/payments/1
```

### **Get Farmer Receipts**
```
GET /api/payments/receipts/farmer/1
```

### **Get Dealer Invoices**
```
GET /api/payments/invoices/dealer/1
```

### **Get Dealer Ratings**
```
GET /api/admin/ratings/dealer/1
```

---

## **NOTES**

✅ All POST/PUT requests require Content-Type: application/json
✅ All requests (except login/register) require Authorization: Bearer {{token}}
✅ Replace IDs (1, 2, 3) with actual values from responses
✅ Dates must be in YYYY-MM-DD format
✅ Amount should be decimal (e.g., 5000.00)
✅ Quantity should be decimal (e.g., 100.0)
✅ Rating must be between 1-5
✅ Status values: AVAILABLE, SOLD, PENDING, COMPLETED, FAILED
✅ Report types: SALES, INVENTORY, REVENUE, PERFORMANCE, AUDIT
