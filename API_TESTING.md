# Vehicle Rental System - API Testing Guide

## Overview
This guide provides complete instructions for testing all API endpoints using curl, Postman, or your REST client.

**Base URL:** `http://localhost:8080/api`

---

## Authentication Endpoints

### 1. Register New User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "newuser@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "9876543210",
    "address": "123 Main Street"
  }'
```

**Success Response (201):**
```json
{
  "id": 3,
  "email": "newuser@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "9876543210",
  "role": "CUSTOMER",
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "success": true,
  "message": "Authentication successful"
}
```

---

### 2. Login User
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@vehiclerental.com",
    "password": "customer123"
  }'
```

**Success Response (200):**
```json
{
  "id": 2,
  "email": "customer@vehiclerental.com",
  "firstName": "Test",
  "lastName": "Customer",
  "phone": "9876543210",
  "role": "CUSTOMER",
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "success": true,
  "message": "Authentication successful"
}
```

---

### 3. Verify Token
```bash
TOKEN="your_jwt_token_here"
curl -X GET http://localhost:8080/api/auth/verify \
  -H "Authorization: Bearer $TOKEN"
```

**Success Response (200):**
```json
{
  "success": true,
  "message": "Token is valid"
}
```

---

## Vehicle Endpoints (Public Access)

### 1. Get All Vehicles
```bash
curl -X GET http://localhost:8080/api/vehicles
```

**Response (200):**
```json
[
  {
    "id": 1,
    "name": "Toyota Camry",
    "model": "2023",
    "vehicleType": "Sedan",
    "registrationNumber": "TC2023001",
    "dailyRate": 50.0,
    "status": "AVAILABLE",
    "fuelType": "Petrol",
    "transmission": "Automatic",
    "capacity": 5,
    "mileage": 15000,
    "imageUrl": "/vehicles/toyota-camry.jpg"
  },
  ...
]
```

### 2. Get Vehicle by ID
```bash
curl -X GET http://localhost:8080/api/vehicles/1
```

**Response (200):**
```json
{
  "id": 1,
  "name": "Toyota Camry",
  "model": "2023",
  "vehicleType": "Sedan",
  "registrationNumber": "TC2023001",
  "dailyRate": 50.0,
  "status": "AVAILABLE",
  "fuelType": "Petrol",
  "transmission": "Automatic",
  "capacity": 5,
  "mileage": 15000,
  "imageUrl": "/vehicles/toyota-camry.jpg"
}
```

### 3. Check Vehicle Availability
```bash
curl -X GET "http://localhost:8080/api/vehicles/check-availability?vehicleId=1&startDate=2024-03-15&endDate=2024-03-20"
```

---

## Vehicle Management (Admin Only)

### 1. Create Vehicle
```bash
TOKEN="admin_token_here"
curl -X POST http://localhost:8080/api/vehicles \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "BMW 3 Series",
    "model": "2023",
    "vehicleType": "Sedan",
    "registrationNumber": "BMW2023001",
    "dailyRate": 150.0,
    "fuelType": "Diesel",
    "transmission": "Automatic",
    "capacity": 5,
    "mileage": 5000
  }'
```

### 2. Update Vehicle
```bash
TOKEN="admin_token_here"
curl -X PUT http://localhost:8080/api/vehicles/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Toyota Camry",
    "model": "2024",
    "vehicleType": "Sedan",
    "registrationNumber": "TC2024001",
    "dailyRate": 55.0,
    "fuelType": "Petrol",
    "transmission": "Automatic",
    "capacity": 5,
    "mileage": 16000
  }'
```

### 3. Delete Vehicle
```bash
TOKEN="admin_token_here"
curl -X DELETE http://localhost:8080/api/vehicles/1 \
  -H "Authorization: Bearer $TOKEN"
```

---

## Booking Endpoints (Authenticated Users)

### 1. Create Booking
```bash
TOKEN="customer_token_here"
curl -X POST http://localhost:8080/api/bookings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId": 1,
    "startDate": "2024-03-15",
    "endDate": "2024-03-20",
    "pickupLocation": "Airport",
    "dropoffLocation": "Downtown"
  }'
```

**Success Response (201):**
```json
{
  "id": 1,
  "userId": 2,
  "vehicleId": 1,
  "vehicleName": "Toyota Camry",
  "startDate": "2024-03-15",
  "endDate": "2024-03-20",
  "pickupLocation": "Airport",
  "dropoffLocation": "Downtown",
  "numberOfDays": 5,
  "dailyRate": 50.0,
  "subtotal": 250.0,
  "taxAmount": 45.0,
  "totalAmount": 295.0,
  "status": "PENDING"
}
```

### 2. Get User's Bookings
```bash
TOKEN="customer_token_here"
curl -X GET http://localhost:8080/api/bookings \
  -H "Authorization: Bearer $TOKEN"
```

### 3. Get Booking Details
```bash
TOKEN="customer_token_here"
curl -X GET http://localhost:8080/api/bookings/1 \
  -H "Authorization: Bearer $TOKEN"
```

### 4. Update Booking
```bash
TOKEN="customer_token_here"
curl -X PUT http://localhost:8080/api/bookings/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "pickupLocation": "Hotel",
    "dropoffLocation": "Train Station"
  }'
```

### 5. Cancel Booking
```bash
TOKEN="customer_token_here"
curl -X DELETE http://localhost:8080/api/bookings/1 \
  -H "Authorization: Bearer $TOKEN"
```

---

## Payment Endpoints (Authenticated Users)

### 1. Process Payment
```bash
TOKEN="customer_token_here"
curl -X POST http://localhost:8080/api/payments \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "bookingId": 1,
    "paymentMethod": "CREDIT_CARD",
    "amount": 295.0
  }'
```

**Success Response (201):**
```json
{
  "id": 1,
  "bookingId": 1,
  "userId": 2,
  "amount": 295.0,
  "taxAmount": 45.0,
  "paymentMethod": "CREDIT_CARD",
  "transactionId": "TXN20240315001",
  "status": "COMPLETED",
  "paymentDate": "2024-03-15T10:30:00"
}
```

### 2. Get Payment Details
```bash
TOKEN="customer_token_here"
curl -X GET http://localhost:8080/api/payments/1 \
  -H "Authorization: Bearer $TOKEN"
```

### 3. Get Invoice
```bash
TOKEN="customer_token_here"
curl -X GET http://localhost:8080/api/payments/invoice/1 \
  -H "Authorization: Bearer $TOKEN"
```

---

## Admin Endpoints (Admin Only)

### 1. Get Dashboard Statistics
```bash
TOKEN="admin_token_here"
curl -X GET http://localhost:8080/api/admin/stats \
  -H "Authorization: Bearer $TOKEN"
```

**Response (200):**
```json
{
  "totalBookings": 10,
  "totalRevenue": 5500.0,
  "activeBookings": 3,
  "totalVehicles": 6,
  "availableVehicles": 4,
  "maintenanceVehicles": 1,
  "averageRating": 4.5
}
```

### 2. Get All Bookings (Admin)
```bash
TOKEN="admin_token_here"
curl -X GET http://localhost:8080/api/admin/bookings \
  -H "Authorization: Bearer $TOKEN"
```

### 3. Get Revenue Reports
```bash
TOKEN="admin_token_here"
curl -X GET http://localhost:8080/api/admin/reports \
  -H "Authorization: Bearer $TOKEN"
```

---

## Error Responses

### 400 - Bad Request
```json
{
  "success": false,
  "error": "Validation failed",
  "statusCode": 400
}
```

### 401 - Unauthorized
```json
{
  "success": false,
  "message": "Invalid token",
  "statusCode": 401
}
```

### 403 - Forbidden
```json
{
  "success": false,
  "error": "Access denied",
  "statusCode": 403
}
```

### 404 - Not Found
```json
{
  "success": false,
  "error": "Resource not found",
  "statusCode": 404
}
```

### 500 - Server Error
```json
{
  "success": false,
  "error": "Internal server error",
  "statusCode": 500
}
```

---

## Using Postman

### Import Collection
1. Open Postman
2. Click "Import"
3. Create requests for each endpoint with:
   - Method (GET, POST, PUT, DELETE)
   - URL
   - Headers (Content-Type, Authorization)
   - Body (JSON for POST/PUT)

### Environment Variables
```
{
  "baseUrl": "http://localhost:8080/api",
  "token": "your_jwt_token_here",
  "adminToken": "admin_jwt_token_here"
}
```

---

## Billing Calculation Example

For a 5-day booking:
- Daily Rate: ₹50
- Subtotal: 50 × 5 = ₹250
- Tax (18% GST): 250 × 0.18 = ₹45
- **Total: ₹295**

---

## Testing Workflow

1. **Register/Login** - Get JWT token
2. **Browse Vehicles** - Check availability
3. **Create Booking** - Make a reservation
4. **Process Payment** - Complete payment
5. **Generate Invoice** - View receipt
6. **Admin Features** - View reports and statistics

---

## Rate Limiting & Performance

- JWT Token Expiration: 24 hours
- Database Connections: 10 (HikariCP)
- Request Timeout: 30 seconds
- API Response Time: < 100ms for most endpoints

---

**Happy Testing!**
