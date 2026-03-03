# Vehicle Rental System - Complete Installation Guide

## Prerequisites

Before installing the application, ensure you have the following:

1. **Java Development Kit (JDK) 17 or higher**
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Verify installation: `java -version`

2. **Maven 3.8.0 or higher**
   - Download from: https://maven.apache.org/download.cgi
   - Verify installation: `mvn --version`

3. **MySQL Server 8.0 or higher**
   - Download from: https://www.mysql.com/downloads/
   - Default credentials: username=root, password=root
   - Verify installation: `mysql -u root -p`

4. **Node.js 16.0 or higher**
   - Download from: https://nodejs.org/
   - Verify installation: `node --version` and `npm --version`

---

## Step-by-Step Installation

### Part 1: MySQL Database Setup

#### 1. Start MySQL Server
```bash
# On Windows
net start MySQL80

# On macOS (if installed via Homebrew)
brew services start mysql

# On Linux
sudo systemctl start mysql
```

#### 2. Create Database and User (if not already created)
```bash
mysql -u root -p

# Enter password: root

# Create database
CREATE DATABASE IF NOT EXISTS vehicle_rental_db;

# Verify
SHOW DATABASES;

# Exit
EXIT;
```

#### 3. Import Schema (Automatic)
The schema will be created automatically when the Spring Boot application starts due to the `spring.jpa.hibernate.ddl-auto=update` configuration.

---

### Part 2: Backend (Java Spring Boot) Setup

#### 1. Navigate to Project Root
```bash
cd /path/to/vehicle-rental-system
```

#### 2. Clean and Build Maven Project
```bash
mvn clean install
```

#### 3. Run Spring Boot Application
```bash
mvn spring-boot:run
```

Or run as a JAR:
```bash
mvn package
java -jar target/vehicle-rental-system-1.0.0.jar
```

#### 4. Verify Backend is Running
- Open browser and go to: `http://localhost:8080/api/vehicles`
- You should see a JSON response with vehicle list

#### Backend Startup Output Should Include:
```
[INIT] Admin user created: admin@vehiclerental.com / admin123
[INIT] Customer user created: customer@vehiclerental.com / customer123
[INIT] Sample vehicles created
Application started successfully on http://localhost:8080
```

---

### Part 3: Frontend (React) Setup

#### 1. Navigate to Frontend Directory
```bash
cd frontend
```

#### 2. Install Dependencies
```bash
npm install
```

#### 3. Start Development Server
```bash
npm run dev
```

#### 4. Verify Frontend is Running
- Open browser and go to: `http://localhost:5173`
- You should see the Vehicle Rental Home page

---

## Testing the Application

### Test Users Created Automatically

#### Admin User
- **Email:** admin@vehiclerental.com
- **Password:** admin123
- **Role:** ADMIN
- **Access:** Admin Dashboard, Vehicle Management, Reports

#### Customer User
- **Email:** customer@vehiclerental.com
- **Password:** customer123
- **Role:** CUSTOMER
- **Access:** Browse vehicles, make bookings, view invoices

### Sample Vehicles
Six sample vehicles are created automatically:
1. Toyota Camry - Sedan - ₹50/day
2. Honda CR-V - SUV - ₹75/day
3. Maruti Swift - Hatchback - ₹35/day
4. Hyundai Creta - SUV - ₹60/day
5. Mahindra XUV500 - SUV - ₹85/day
6. Tata Tiago - Hatchback - ₹30/day

### Login Flow Test
1. Go to `http://localhost:5173/login`
2. Enter email: `customer@vehiclerental.com`
3. Enter password: `customer123`
4. Click Login
5. You should be redirected to the home page

### Admin Dashboard Test
1. Login with admin credentials
2. Go to `http://localhost:5173/admin/dashboard`
3. View statistics, vehicle management, and reports

---

## API Endpoints Reference

### Authentication
```
POST /api/auth/register - Register new user
POST /api/auth/login - Login user
GET /api/auth/verify - Verify JWT token
```

### Vehicles
```
GET /api/vehicles - Get all vehicles
GET /api/vehicles/{id} - Get vehicle details
POST /api/vehicles - Create vehicle (Admin only)
PUT /api/vehicles/{id} - Update vehicle (Admin only)
DELETE /api/vehicles/{id} - Delete vehicle (Admin only)
```

### Bookings
```
POST /api/bookings - Create booking
GET /api/bookings - Get user's bookings
GET /api/bookings/{id} - Get booking details
PUT /api/bookings/{id} - Update booking
DELETE /api/bookings/{id} - Cancel booking
GET /api/bookings/check-availability - Check vehicle availability
```

### Payments
```
POST /api/payments - Process payment
GET /api/payments/{id} - Get payment details
GET /api/payments/invoice/{id} - Get invoice
```

### Admin
```
GET /api/admin/stats - Get dashboard statistics
GET /api/admin/bookings - Get all bookings
GET /api/admin/reports - Get revenue reports
```

---

## Troubleshooting

### Issue: "Connection refused" on database connection

**Solution:**
```bash
# Make sure MySQL is running
mysql -u root -p

# If not running, start MySQL:
# Windows: net start MySQL80
# macOS: brew services start mysql
# Linux: sudo systemctl start mysql
```

### Issue: "Port 8080 already in use"

**Solution:**
```bash
# Kill the process using port 8080
# Windows (Command Prompt as Admin):
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# macOS/Linux:
lsof -i :8080
kill -9 <PID>

# Or change port in application.properties:
server.port=8081
```

### Issue: "Port 5173 already in use"

**Solution:**
```bash
# Linux/macOS:
lsof -i :5173
kill -9 <PID>

# Or specify different port:
npm run dev -- --port 3000
```

### Issue: "Maven not found"

**Solution:**
```bash
# Add Maven to PATH or use full path:
/usr/local/maven/bin/mvn clean install

# Or download and install Maven globally
```

### Issue: "Node.js not found"

**Solution:**
```bash
# Download and install Node.js from https://nodejs.org/
# Then verify:
node --version
npm --version
```

### Issue: "Database tables not created"

**Solution:**
```bash
# Check if database exists:
mysql -u root -p -e "SHOW DATABASES LIKE 'vehicle_rental_db';"

# Create database manually:
mysql -u root -p
CREATE DATABASE IF NOT EXISTS vehicle_rental_db;

# The tables will be created automatically when Spring Boot starts
```

### Issue: "401 Unauthorized errors"

**Solution:**
```
1. Make sure you're logged in
2. Check that JWT token is stored in localStorage
3. Verify that backend JWT configuration is correct
4. Check JWT token expiration (default: 24 hours)
5. Clear localStorage and login again if needed
```

---

## Configuration Files

### Backend Configuration
**File:** `src/main/resources/application.properties`

Key settings:
- `server.port=8080` - Backend server port
- `spring.datasource.url` - MySQL connection URL
- `spring.datasource.username` - MySQL username
- `spring.datasource.password` - MySQL password
- `jwt.secret` - JWT secret key (change in production)
- `jwt.expiration` - Token expiration time in milliseconds

### Frontend Configuration
**File:** `frontend/.env`

Key settings:
- `VITE_API_BASE_URL` - Backend API URL

---

## Production Deployment

### Backend (Java)
```bash
# Build JAR
mvn package -DskipTests

# Deploy to server
# Copy target/vehicle-rental-system-1.0.0.jar to server

# Run on server
java -jar vehicle-rental-system-1.0.0.jar
```

### Frontend (React)
```bash
# Build for production
npm run build

# Deploy the dist folder to static hosting
# (Nginx, Apache, AWS S3, Vercel, etc.)
```

### Important Production Changes Required:
1. Change JWT secret in `application.properties` to a long random string
2. Update MySQL password from default "root"
3. Configure CORS origins in `SecurityConfig.java` for production domain
4. Update `frontend/.env` with production API URL
5. Enable HTTPS for all connections
6. Set `spring.jpa.hibernate.ddl-auto=validate` to prevent accidental schema changes

---

## Database Backup

### Backup Database
```bash
mysqldump -u root -p vehicle_rental_db > backup.sql
```

### Restore Database
```bash
mysql -u root -p vehicle_rental_db < backup.sql
```

---

## Support & Documentation

For more information:
- Backend: See `README.md` in project root
- Frontend: See `frontend/` directory
- API: See endpoint reference above
- Architecture: See `PROJECT_SUMMARY.md`

---

## Quick Reference Commands

```bash
# Backend
mvn clean install                  # Build backend
mvn spring-boot:run               # Run backend
mvn package                       # Package for deployment

# Frontend
npm install                       # Install dependencies
npm run dev                       # Development server
npm run build                     # Production build

# MySQL
mysql -u root -p                 # Connect to MySQL
SHOW DATABASES;                  # List databases
USE vehicle_rental_db;           # Select database
SHOW TABLES;                     # Show tables

# Testing
curl http://localhost:8080/api/vehicles  # Test backend API
curl http://localhost:5173       # Test frontend
```

---

**Setup Complete!** Your Vehicle Rental System is ready to use.
