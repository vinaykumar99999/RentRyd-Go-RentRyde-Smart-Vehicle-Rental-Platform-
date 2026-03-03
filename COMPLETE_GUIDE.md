# Vehicle Rental System - Complete Project Guide

## 📋 Table of Contents
1. [Project Overview](#project-overview)
2. [Tech Stack](#tech-stack)
3. [Project Structure](#project-structure)
4. [Quick Start](#quick-start)
5. [Detailed Setup](#detailed-setup)
6. [Features & Functionality](#features--functionality)
7. [Testing](#testing)
8. [Deployment](#deployment)
9. [Troubleshooting](#troubleshooting)

---

## Project Overview

The Vehicle Rental System is a complete, production-ready web application for managing vehicle rentals. It includes:

- **Admin Dashboard** - Manage vehicles, view bookings, generate reports
- **Customer Portal** - Browse vehicles, make bookings, view invoices
- **Payment Processing** - Automatic billing with 18% GST
- **Inventory Management** - Track vehicle availability
- **Revenue Reports** - Analyze business metrics

### Key Features
✅ User Authentication (Registration/Login with JWT)
✅ Vehicle Catalog with Advanced Filtering
✅ Real-time Availability Checking
✅ Automated Billing & Invoicing
✅ Admin Dashboard with Statistics
✅ Responsive Design (Mobile/Tablet/Desktop)
✅ Role-based Access Control
✅ Database-backed with MySQL
✅ RESTful API Architecture
✅ Production-ready Code

---

## Tech Stack

### Frontend
- **React 18** - UI Framework
- **Vite** - Build Tool
- **React Router v6** - Client-side Navigation
- **Axios** - HTTP Client
- **Tailwind CSS** - Styling
- **Date-fns** - Date Manipulation

### Backend
- **Java 17** - Language
- **Spring Boot 3.1** - Framework
- **Spring Data JPA** - ORM
- **Spring Security** - Authentication/Authorization
- **MySQL 8.0** - Database
- **JWT** - Token-based Auth
- **Maven** - Build Tool

### Infrastructure
- **Apache Tomcat** - Web Server (Embedded)
- **HikariCP** - Connection Pooling
- **Hibernate** - ORM Framework

---

## Project Structure

```
vehicle-rental-system/
├── src/main/java/com/vehiclerental/
│   ├── controller/              # REST API Endpoints
│   │   ├── AuthController.java
│   │   ├── VehicleController.java
│   │   ├── BookingController.java
│   │   ├── PaymentController.java
│   │   └── AdminController.java
│   ├── service/                 # Business Logic
│   │   ├── AuthService.java
│   │   ├── VehicleService.java
│   │   ├── BookingService.java
│   │   ├── PaymentService.java
│   │   └── AdminService.java
│   ├── repository/              # Data Access
│   │   ├── UserRepository.java
│   │   ├── VehicleRepository.java
│   │   ├── BookingRepository.java
│   │   └── PaymentRepository.java
│   ├── model/                   # JPA Entities
│   │   ├── User.java
│   │   ├── Vehicle.java
│   │   ├── Booking.java
│   │   ├── Payment.java
│   │   └── AuditLog.java
│   ├── dto/                     # Data Transfer Objects
│   │   ├── AuthRequest.java
│   │   ├── AuthResponse.java
│   │   ├── VehicleDTO.java
│   │   ├── BookingDTO.java
│   │   └── PaymentDTO.java
│   ├── security/                # Security Components
│   │   ├── JwtTokenProvider.java
│   │   └── JwtAuthFilter.java
│   ├── config/                  # Configuration Classes
│   │   ├── SecurityConfig.java
│   │   └── DataInitializer.java
│   └── VehicleRentalApplication.java  # Main Application
│
├── frontend/
│   ├── src/
│   │   ├── components/          # Reusable React Components
│   │   │   ├── Navbar.jsx
│   │   │   ├── Footer.jsx
│   │   │   ├── ProtectedRoute.jsx
│   │   │   └── ...
│   │   ├── pages/               # Page Components
│   │   │   ├── Home.jsx
│   │   │   ├── Login.jsx
│   │   │   ├── Register.jsx
│   │   │   ├── Vehicles.jsx
│   │   │   ├── VehicleDetail.jsx
│   │   │   ├── MyBookings.jsx
│   │   │   ├── BookingPayment.jsx
│   │   │   ├── Invoice.jsx
│   │   │   ├── AdminDashboard.jsx
│   │   │   └── AdminVehicles.jsx
│   │   ├── services/            # API & Auth Services
│   │   │   ├── api.js
│   │   │   └── auth.js
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   ├── vite.config.js
│   └── .env
│
├── src/main/resources/
│   ├── application.properties   # Backend Configuration
│   └── schema.sql               # Database Schema
│
├── pom.xml                      # Maven Dependencies
├── README.md                    # Project Overview
├── INSTALLATION_GUIDE.md        # Setup Instructions
├── API_TESTING.md               # API Documentation
└── COMPLETE_GUIDE.md            # This File
```

---

## Quick Start

### Minimum Setup (5 minutes)

```bash
# 1. Start MySQL
# Windows: net start MySQL80
# macOS: brew services start mysql
# Linux: sudo systemctl start mysql

# 2. Build and Run Backend
mvn clean install
mvn spring-boot:run

# 3. In another terminal, Start Frontend
cd frontend
npm install
npm run dev

# 4. Open Browser
# Frontend: http://localhost:5173
# Backend API: http://localhost:8080/api

# 5. Login with test credentials
# Email: customer@vehiclerental.com
# Password: customer123
```

---

## Detailed Setup

### Prerequisites Check
```bash
# Check Java
java -version  # Should be 17 or higher

# Check Maven
mvn --version  # Should be 3.8.0 or higher

# Check MySQL
mysql --version  # Should be 8.0 or higher

# Check Node.js
node --version  # Should be 16 or higher
npm --version   # Should be 8 or higher
```

### Backend Setup

#### Step 1: Database Configuration
```bash
# MySQL Default Credentials
# Username: root
# Password: root

# If different, update:
# src/main/resources/application.properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

#### Step 2: Build
```bash
mvn clean install
# This downloads dependencies and builds the project
```

#### Step 3: Run
```bash
mvn spring-boot:run
# Application starts on http://localhost:8080
```

#### Step 4: Verify
```bash
# Open terminal and test API:
curl http://localhost:8080/api/vehicles

# Should return JSON array of vehicles
```

### Frontend Setup

#### Step 1: Install Dependencies
```bash
cd frontend
npm install
```

#### Step 2: Configure API URL (Optional)
```bash
# Update frontend/.env if backend is on different port
VITE_API_BASE_URL=http://localhost:8080/api
```

#### Step 3: Run Development Server
```bash
npm run dev
# Application starts on http://localhost:5173
```

#### Step 4: Access Application
```
Open browser: http://localhost:5173
Login: customer@vehiclerental.com / customer123
```

---

## Features & Functionality

### 1. Authentication & Authorization
- **Registration**: Create new customer account
- **Login**: Secure JWT-based authentication
- **Roles**: CUSTOMER and ADMIN roles
- **Protected Routes**: Role-based access control

### 2. Vehicle Management
- **Browse**: View all available vehicles
- **Filter**: Search by type, price, capacity
- **Details**: View vehicle specifications
- **Admin CRUD**: Create, update, delete vehicles

### 3. Booking System
- **Availability Check**: Real-time vehicle availability
- **Create Booking**: Select dates and location
- **View Bookings**: Track your reservations
- **Manage Bookings**: Update or cancel bookings
- **Status Tracking**: PENDING → CONFIRMED → ACTIVE → COMPLETED

### 4. Payment & Billing
- **Automated Billing**: Calculate cost with 18% GST
- **Payment Methods**: Multiple payment options
- **Invoice Generation**: PDF-ready invoices
- **Payment History**: Track all transactions

### 5. Admin Features
- **Dashboard**: View key metrics
- **Statistics**: Revenue, bookings, vehicles
- **Vehicle Inventory**: Manage fleet
- **Booking Management**: View all bookings
- **Reports**: Generate revenue reports

### 6. User Experience
- **Responsive Design**: Works on all devices
- **Real-time Validation**: Immediate error feedback
- **Loading States**: Visual feedback for actions
- **Error Handling**: Clear error messages
- **Notifications**: Success/failure alerts

---

## Testing

### Test Credentials

#### Admin Account
```
Email: admin@vehiclerental.com
Password: admin123
Role: ADMIN
Access: Admin Dashboard, Vehicle Management
```

#### Customer Account
```
Email: customer@vehiclerental.com
Password: customer123
Role: CUSTOMER
Access: Browse, Book, View Invoices
```

### Sample Vehicles
1. Toyota Camry - ₹50/day
2. Honda CR-V - ₹75/day
3. Maruti Swift - ₹35/day
4. Hyundai Creta - ₹60/day
5. Mahindra XUV500 - ₹85/day
6. Tata Tiago - ₹30/day

### Test Flow

#### As Customer
1. Go to http://localhost:5173
2. Click "Login"
3. Enter customer credentials
4. Browse vehicles
5. Click "Book Now" on any vehicle
6. Select dates and locations
7. Complete payment
8. View invoice

#### As Admin
1. Login with admin credentials
2. Click "Admin Dashboard"
3. View statistics
4. Click "Manage Vehicles"
5. Add/Edit/Delete vehicles
6. View all bookings and reports

### API Testing

```bash
# Get all vehicles (no auth required)
curl http://localhost:8080/api/vehicles

# Register new user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User",
    "phone": "9999999999",
    "address": "123 Main St"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@vehiclerental.com",
    "password": "customer123"
  }'

# See API_TESTING.md for all endpoint examples
```

---

## Deployment

### Production Build

#### Backend
```bash
# Build JAR
mvn package -DskipTests

# Deploy
java -jar target/vehicle-rental-system-1.0.0.jar
```

#### Frontend
```bash
# Build
npm run build

# Output: dist/ folder (deploy to static host)
# Options: Nginx, Apache, AWS S3, Vercel, Netlify
```

### Production Configuration

#### Backend (application.properties)
```properties
# Change these for production:
server.port=8080
spring.datasource.url=jdbc:mysql://prod-host:3306/vehicle_rental_db
spring.datasource.username=prod_user
spring.datasource.password=secure_password_here
jwt.secret=very_long_random_secure_key_change_this
spring.jpa.hibernate.ddl-auto=validate
logging.level.root=WARN
```

#### Frontend (.env)
```
VITE_API_BASE_URL=https://api.yourdomain.com/api
```

#### Security Checklist
- ✅ Change JWT secret
- ✅ Change MySQL password
- ✅ Update CORS origins in SecurityConfig
- ✅ Enable HTTPS
- ✅ Set ddl-auto to validate
- ✅ Configure firewall rules
- ✅ Set up SSL certificates
- ✅ Configure database backups

---

## Troubleshooting

### Common Issues & Solutions

#### 1. "Connection Refused" (MySQL)
```bash
# Check MySQL status
mysql -u root -p

# Start MySQL
# Windows: net start MySQL80
# macOS: brew services start mysql
# Linux: sudo systemctl start mysql
```

#### 2. "Port Already in Use"
```bash
# Find process
lsof -i :8080  (for backend)
lsof -i :5173  (for frontend)

# Kill process
kill -9 <PID>

# Or change port in application.properties
server.port=8081
```

#### 3. "Maven Not Found"
```bash
# Install Maven globally
# Download from https://maven.apache.org/download.cgi
# Add to PATH environment variable

# Or use wrapper
./mvnw clean install
```

#### 4. "Node Modules Error"
```bash
# Clean install
rm -rf node_modules package-lock.json
npm install
```

#### 5. "JWT Token Invalid/Expired"
```
- Clear browser localStorage: F12 → Application → Clear Storage
- Login again to get new token
- Check token expiration (24 hours)
```

#### 6. "API Call Fails (CORS Error)"
```
- Verify backend is running on http://localhost:8080
- Check frontend API URL in .env
- Ensure CORS is enabled in SecurityConfig
```

#### 7. "Database Tables Not Created"
```bash
# Manual table creation
mysql -u root -p vehicle_rental_db < src/main/resources/schema.sql

# Or check Hibernate logs for DDL statements
logging.level.org.hibernate.SQL=DEBUG
```

### Debug Mode

#### Enable Debug Logging
```properties
# In application.properties
logging.level.com.vehiclerental=DEBUG
logging.level.org.springframework=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

#### Browser Developer Tools
```javascript
// Check JWT token
console.log(localStorage.getItem('authToken'));

// Check user data
console.log(JSON.parse(localStorage.getItem('user')));

// Check API calls
// Open Network tab (F12) and observe requests/responses
```

---

## Maintenance & Support

### Regular Tasks
- **Database Backups**: Daily backups of MySQL
- **Log Rotation**: Manage application logs
- **Updates**: Keep dependencies updated
- **Monitoring**: Monitor server health

### Backup Commands
```bash
# Backup database
mysqldump -u root -p vehicle_rental_db > backup_$(date +%Y%m%d).sql

# Restore database
mysql -u root -p vehicle_rental_db < backup_20240315.sql
```

### Updating Dependencies

```bash
# Backend
mvn versions:display-dependency-updates

# Frontend
npm outdated
npm update
```

---

## Documentation Files

| File | Purpose |
|------|---------|
| README.md | Project overview and features |
| INSTALLATION_GUIDE.md | Step-by-step setup instructions |
| API_TESTING.md | API endpoints and testing examples |
| QUICK_START.md | 5-minute quick start guide |
| SETUP_GUIDE.md | Detailed configuration guide |
| COMPLETE_GUIDE.md | This comprehensive guide |

---

## Performance Optimization

### Database
- ✅ Indexed key columns (email, status, dates)
- ✅ Connection pooling with HikariCP
- ✅ Lazy loading for relationships
- ✅ Query optimization in services

### API
- ✅ Pagination for large datasets
- ✅ Caching where appropriate
- ✅ Efficient database queries
- ✅ Response compression

### Frontend
- ✅ Component code splitting
- ✅ Lazy loading with React Router
- ✅ CSS minification
- ✅ Image optimization

---

## Support & Contact

For issues, questions, or feature requests:

1. Check documentation files
2. Review API_TESTING.md for endpoint issues
3. Check TROUBLESHOOTING section above
4. Review logs for error messages
5. Verify prerequisites are installed

---

## License

Vehicle Rental System v1.0.0 - Full Stack Application

---

## Summary

You now have a **complete, production-ready vehicle rental management system** with:

- ✅ Fully functional backend (Java Spring Boot)
- ✅ Responsive frontend (React)
- ✅ MySQL database with proper schema
- ✅ JWT authentication
- ✅ 20+ API endpoints
- ✅ Admin and customer features
- ✅ Comprehensive documentation
- ✅ Ready for deployment

**Start using it now by following the Quick Start section above!**

---

**Version 1.0.0** - March 2024
Last Updated: 2024-03-15
Status: Production Ready ✅
