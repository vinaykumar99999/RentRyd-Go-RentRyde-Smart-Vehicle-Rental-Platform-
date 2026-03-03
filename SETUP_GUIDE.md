# Vehicle Rental System - Complete Setup Guide

This guide will walk you through setting up and running the entire Vehicle Rental Management System.

## System Requirements

- **Java**: JDK 17 or higher
- **Maven**: 3.6.0 or higher
- **MySQL**: 8.0 or higher
- **Node.js**: 16 or higher
- **npm/pnpm**: Latest version

## Step 1: Clone & Extract Project

```bash
# Extract the project files to your desired location
cd vehicle-rental-system
```

## Step 2: Database Setup

### Option A: Using MySQL CLI

```bash
# Start MySQL
mysql -u root -p

# Create database
CREATE DATABASE vehicle_rental_db;

# Switch to the database
USE vehicle_rental_db;

# Execute schema (paste content from src/main/resources/schema.sql)
# The schema.sql file contains all table definitions and sample data
```

### Option B: Using MySQL Workbench

1. Open MySQL Workbench
2. Click "File" → "Open SQL Script"
3. Navigate to `src/main/resources/schema.sql`
4. Execute the script (Ctrl+Shift+Enter)

## Step 3: Configure Backend

### Update Database Credentials

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/vehicle_rental_db
spring.datasource.username=root
spring.datasource.password=your_mysql_password

# JWT Secret (IMPORTANT: Change this in production!)
jwt.secret=your_very_long_secret_key_that_should_be_at_least_32_characters_long

# Expiration (24 hours in milliseconds)
jwt.expiration=86400000
```

## Step 4: Build & Run Backend

```bash
# Navigate to project root
cd /path/to/vehicle-rental-system

# Clean and build
mvn clean install

# Run Spring Boot application
mvn spring-boot:run

# OR use your IDE to run VehicleRentalApplication.java
```

**Success Message**: You should see "Tomcat started on port(s): 8080"

**Backend runs on**: http://localhost:8080

## Step 5: Setup Frontend

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies (choose one)
npm install
# OR
pnpm install

# Start development server
npm run dev
# OR
pnpm dev
```

**Frontend runs on**: http://localhost:3000

## Step 6: Access Application

1. Open browser and go to: http://localhost:3000
2. You should see the homepage with login/register options
3. Backend API will be available at: http://localhost:8080/api

## Step 7: Test Application

### Register New User
1. Click "Register"
2. Fill in details:
   - Email: youremail@example.com
   - Password: yourpassword123
   - First Name: Your Name
   - Last Name: Your Surname
   - Phone: 1234567890 (optional)
   - Address: Your Address (optional)
3. Submit to create account

### Login
1. Click "Login"
2. Enter your credentials
3. You'll be redirected to home page

### Browse Vehicles
1. Click "Vehicles" in navbar
2. View available vehicles
3. Click on any vehicle to see details

### Make Booking
1. Click on a vehicle
2. Select Start and End dates
3. Click "Book Now"
4. You'll be redirected to payment page

### Make Payment
1. On payment page, select payment method
2. Enter dummy card details (for testing)
3. Click "Pay"
4. After successful payment, view invoice

### View Bookings
1. Click "My Bookings" in navbar
2. View all your bookings
3. See booking details, status, and pricing
4. Can cancel pending bookings

### Admin Dashboard (if ADMIN role)
1. Login with admin account (need to create via database)
2. Click "Admin" in navbar
3. View dashboard statistics
4. Manage vehicles and bookings

## Database Sample Data

The schema.sql includes sample data:

**Sample Vehicles**:
- Toyota Camry (Sedan) - ₹50/day
- Honda CR-V (SUV) - ₹75/day
- Maruti Swift (Hatchback) - ₹35/day
- Hyundai Creta (SUV) - ₹60/day
- Mahindra XUV500 (SUV) - ₹85/day
- Tata Tiago (Hatchback) - ₹30/day

**Create Admin User** (via MySQL):

```sql
INSERT INTO users (email, password, first_name, last_name, phone, role, created_at, updated_at)
VALUES ('admin@example.com', '$2a$10$...hashed_password...', 'Admin', 'User', '9999999999', 'ADMIN', NOW(), NOW());

-- Use an online BCrypt generator to hash 'admin123' and replace the hash above
-- BCrypt hash of 'admin123': $2a$10$aMVNp/Yt.DjDpbJBMdFuB.J2qCy5K5J8ZxL9Z2Z2Z2Z2Z2Z2Z
```

Or login with a regular user account and change the role in database:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'youremail@example.com';
```

## Project Structure Overview

```
vehicle-rental-system/
│
├── src/main/java/com/vehiclerental/
│   ├── VehicleRentalApplication.java     (Main Spring Boot app)
│   ├── controller/                       (REST endpoints)
│   │   ├── AuthController.java
│   │   ├── VehicleController.java
│   │   ├── BookingController.java
│   │   ├── PaymentController.java
│   │   └── AdminController.java
│   ├── service/                          (Business logic)
│   │   ├── AuthService.java
│   │   ├── VehicleService.java
│   │   ├── BookingService.java
│   │   ├── PaymentService.java
│   │   └── AdminService.java
│   ├── model/                            (JPA Entities)
│   │   ├── User.java
│   │   ├── Vehicle.java
│   │   ├── Booking.java
│   │   ├── Payment.java
│   │   └── AuditLog.java
│   ├── repository/                       (Data Access)
│   │   ├── UserRepository.java
│   │   ├── VehicleRepository.java
│   │   ├── BookingRepository.java
│   │   └── PaymentRepository.java
│   ├── dto/                              (Data Transfer Objects)
│   │   ├── AuthRequest.java
│   │   ├── AuthResponse.java
│   │   ├── ApiResponse.java
│   │   ├── VehicleDTO.java
│   │   ├── BookingDTO.java
│   │   └── PaymentDTO.java
│   ├── security/                         (JWT & Auth)
│   │   ├── JwtTokenProvider.java
│   │   └── JwtAuthFilter.java
│   └── config/                           (Spring Config)
│       └── SecurityConfig.java
│
├── src/main/resources/
│   ├── application.properties             (Spring Boot config)
│   └── schema.sql                        (Database schema)
│
├── frontend/
│   ├── src/
│   │   ├── pages/                        (React pages)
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
│   │   ├── components/                   (Reusable components)
│   │   │   ├── Navbar.jsx
│   │   │   ├── Footer.jsx
│   │   │   └── ProtectedRoute.jsx
│   │   ├── services/                     (API & Auth)
│   │   │   ├── api.js                   (Axios instance)
│   │   │   └── auth.js                  (Auth helpers)
│   │   ├── App.jsx                      (Main app component)
│   │   ├── main.jsx                     (React entry point)
│   │   └── index.css                    (Tailwind CSS)
│   ├── vite.config.js                   (Vite config)
│   ├── tailwind.config.js               (Tailwind config)
│   └── package.json                     (Dependencies)
│
├── pom.xml                              (Maven dependencies)
├── README.md                            (Project documentation)
└── SETUP_GUIDE.md                       (This file)
```

## API Testing

### Using Postman

1. Download and install Postman
2. Create a new collection
3. Add requests for:

**Register**
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123",
  "firstName": "Test",
  "lastName": "User",
  "phone": "1234567890"
}
```

**Login**
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123"
}
```

**Get Vehicles**
```
GET http://localhost:8080/api/vehicles
Authorization: Bearer {token}
```

## Troubleshooting

### Backend Issues

**"Connection refused" on port 8080**
- Check if another app is using port 8080
- Kill process: `lsof -i :8080` → `kill -9 {PID}`

**"Access denied for user 'root'@'localhost'"**
- Verify MySQL password in application.properties
- Ensure MySQL service is running

**"Unknown database 'vehicle_rental_db'"**
- Run schema.sql to create database
- Verify database name matches in application.properties

### Frontend Issues

**"Cannot GET /api/vehicles"**
- Verify backend is running on port 8080
- Check CORS configuration in SecurityConfig
- Clear browser cache and hard refresh (Ctrl+Shift+R)

**"Module not found" errors**
- Run `npm install` or `pnpm install` again
- Delete `node_modules` and reinstall

### Authentication Issues

**"401 Unauthorized" errors**
- Clear localStorage: Open DevTools → Application → localStorage → Clear All
- Login again
- Check JWT secret matches in application.properties

**"Token is invalid or expired"**
- Tokens expire after 24 hours
- Clear localStorage and login again
- Check jwt.expiration setting in application.properties

## Performance Tips

1. **Database Indexing**: Schema includes indexes on frequently queried columns
2. **Lazy Loading**: Entities use FetchType.LAZY to reduce queries
3. **Frontend Caching**: Vehicles list is cached in component state
4. **API Efficiency**: Single queries for most operations

## Security Checklist

- [ ] Change JWT secret to a strong random value
- [ ] Update database password
- [ ] Never commit secrets to version control
- [ ] Use HTTPS in production
- [ ] Enable CORS only for trusted origins
- [ ] Set appropriate password policies
- [ ] Implement rate limiting on auth endpoints
- [ ] Add CSRF protection for form submissions

## Next Steps

1. **Customize**: Add your branding, colors, and company info
2. **Extend**: Add more features like insurance options, discounts
3. **Deploy**: Follow deployment guides for your hosting platform
4. **Monitor**: Setup logging and monitoring for production
5. **Scale**: Consider database optimization and caching layers

## Support & Resources

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **React Docs**: https://react.dev
- **Tailwind CSS**: https://tailwindcss.com
- **MySQL Docs**: https://dev.mysql.com/doc/

## Contact & Support

For issues or questions:
1. Check the troubleshooting section
2. Review application logs
3. Verify all configuration settings
4. Check component source code for usage examples

Happy coding!
