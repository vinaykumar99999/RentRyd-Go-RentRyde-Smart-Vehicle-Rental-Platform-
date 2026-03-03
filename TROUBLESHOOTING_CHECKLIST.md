# Vehicle Rental System - Troubleshooting Checklist

Quick reference guide to solve common issues.

---

## ✅ Pre-Installation Checklist

- [ ] Java 17+ installed: `java -version`
- [ ] Maven 3.8+ installed: `mvn --version`
- [ ] MySQL 8.0+ installed: `mysql --version`
- [ ] Node.js 16+ installed: `node --version`
- [ ] npm 8+ installed: `npm --version`
- [ ] MySQL server running
- [ ] Port 8080 available (backend)
- [ ] Port 5173 available (frontend)
- [ ] Port 3306 available (database)

---

## 🔴 Issue: Backend Won't Start

### Symptom
```
Error: Failed to start application
Cannot connect to port 8080
```

### Checklist
- [ ] Run `mvn clean install` first
- [ ] Verify Java is installed: `java -version`
- [ ] Check port 8080 is free:
  - Windows: `netstat -ano | findstr :8080`
  - Mac/Linux: `lsof -i :8080`
- [ ] Kill process using port 8080 if needed
- [ ] Check MySQL is running:
  - Windows: `net start MySQL80`
  - Mac: `brew services start mysql`
  - Linux: `sudo systemctl start mysql`
- [ ] Verify MySQL credentials in `application.properties`:
  ```properties
  spring.datasource.username=root
  spring.datasource.password=root
  ```
- [ ] Try running with explicit port: `mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8080"`
- [ ] Check Maven build output for errors
- [ ] Delete `target/` folder and rebuild: `mvn clean install`

### Quick Fix
```bash
# Kill process on port 8080
# Windows (as Admin)
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Mac/Linux
lsof -i :8080
kill -9 <PID>

# Then run again
mvn spring-boot:run
```

---

## 🔴 Issue: Database Connection Failed

### Symptom
```
Access denied for user 'root'@'localhost'
Cannot establish connection to MySQL
```

### Checklist
- [ ] MySQL service is running
- [ ] MySQL default credentials are correct (root/root)
- [ ] Check MySQL is listening on port 3306:
  ```bash
  mysql -u root -p
  # Enter password: root
  ```
- [ ] Database exists:
  ```sql
  SHOW DATABASES LIKE 'vehicle_rental_db';
  ```
- [ ] If database missing, create it:
  ```sql
  CREATE DATABASE vehicle_rental_db;
  ```
- [ ] Check `application.properties` for correct connection string:
  ```properties
  spring.datasource.url=jdbc:mysql://localhost:3306/vehicle_rental_db
  spring.datasource.username=root
  spring.datasource.password=root
  ```
- [ ] Update password in `application.properties` if you changed MySQL password

### Quick Fix
```bash
# Reset MySQL to default
# Windows
net stop MySQL80
net start MySQL80

# Mac
brew services restart mysql

# Linux
sudo systemctl restart mysql

# Verify connection
mysql -u root -p
# Password: root
SHOW DATABASES;
EXIT;
```

---

## 🔴 Issue: Tables Not Created

### Symptom
```
Table 'vehicle_rental_db.users' doesn't exist
Error while accessing database
```

### Checklist
- [ ] Database exists: `SHOW DATABASES LIKE 'vehicle_rental_db';`
- [ ] Check if tables exist: `USE vehicle_rental_db; SHOW TABLES;`
- [ ] If no tables, check Hibernate config:
  ```properties
  spring.jpa.hibernate.ddl-auto=update  # Should be update or create
  ```
- [ ] Backend has started at least once (Hibernate creates tables on startup)
- [ ] Check backend logs for table creation messages
- [ ] Verify no errors during startup

### Quick Fix
```bash
# 1. Stop backend
# 2. Manually create tables
mysql -u root -p vehicle_rental_db < src/main/resources/schema.sql

# 3. Or delete database and let Hibernate recreate
mysql -u root -p
DROP DATABASE vehicle_rental_db;
CREATE DATABASE vehicle_rental_db;
# Then restart backend

# 4. Verify tables created
SHOW TABLES;
```

---

## 🔴 Issue: Frontend Won't Start

### Symptom
```
npm ERR! Can't find module
Port 5173 already in use
Vite server failed
```

### Checklist
- [ ] Node.js installed: `node --version`
- [ ] npm installed: `npm --version`
- [ ] In `frontend/` directory: `pwd` should end with `/frontend`
- [ ] Dependencies installed: `npm install`
- [ ] Port 5173 is free:
  - Windows: `netstat -ano | findstr :5173`
  - Mac/Linux: `lsof -i :5173`
- [ ] Delete `node_modules/` and reinstall:
  ```bash
  rm -rf node_modules package-lock.json
  npm install
  ```
- [ ] Check `package.json` exists
- [ ] Verify `.env` file exists with correct API URL

### Quick Fix
```bash
# Kill process on port 5173
# Windows (as Admin)
netstat -ano | findstr :5173
taskkill /PID <PID> /F

# Mac/Linux
lsof -i :5173
kill -9 <PID>

# Clean install
rm -rf node_modules
npm install
npm run dev
```

---

## 🔴 Issue: API Calls Fail (CORS Error)

### Symptom
```
Access to XMLHttpRequest blocked by CORS policy
No 'Access-Control-Allow-Origin' header
```

### Checklist
- [ ] Backend is running on `http://localhost:8080`
- [ ] Frontend is calling correct API URL: `http://localhost:8080/api`
- [ ] Check frontend `.env` file:
  ```
  VITE_API_BASE_URL=http://localhost:8080/api
  ```
- [ ] Check backend CORS configuration in `SecurityConfig.java`:
  ```java
  configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:5173"));
  ```
- [ ] Browser has correct API base URL in Network tab (F12)
- [ ] Backend server is fully started (wait a few seconds)

### Quick Fix
```bash
# 1. Restart backend
mvn spring-boot:run

# 2. Clear browser cache
# F12 → Application → Clear All

# 3. Check Network tab in DevTools
# Should show requests to http://localhost:8080/api

# 4. If issue persists, update CORS in SecurityConfig.java
configuration.setAllowedOrigins(Arrays.asList("*"));  # Allow all (dev only)
```

---

## 🔴 Issue: Login Not Working

### Symptom
```
Invalid credentials
User not found
Cannot login
```

### Checklist
- [ ] User exists in database: `SELECT * FROM users;`
- [ ] Default users created:
  - `admin@vehiclerental.com` / `admin123`
  - `customer@vehiclerental.com` / `customer123`
- [ ] Correct email format (lowercase)
- [ ] Password is correct (case-sensitive)
- [ ] Backend API is responding:
  ```bash
  curl http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d '{"email":"customer@vehiclerental.com","password":"customer123"}'
  ```
- [ ] JWT token is being returned in response
- [ ] Browser localStorage is storing token:
  - F12 → Application → Local Storage → authToken

### Quick Fix
```bash
# 1. Create test user manually
mysql -u root -p vehicle_rental_db

# 2. Password must be hashed (use backend to register)
# Or delete user and register new one

# 3. Clear browser storage
# F12 → Application → Clear All

# 4. Reload page and try login again
# http://localhost:5173/login
```

---

## 🔴 Issue: 401 Unauthorized Errors

### Symptom
```
401 Unauthorized
Invalid token
Access denied
```

### Checklist
- [ ] Login first to get JWT token
- [ ] Token is stored in localStorage:
  ```javascript
  console.log(localStorage.getItem('authToken'));
  ```
- [ ] Token is being sent in request headers:
  - F12 → Network → Find API request → Headers
  - Should have: `Authorization: Bearer <token>`
- [ ] Token is not expired (24-hour expiration)
- [ ] Token format is correct: `Bearer <jwt_string>`
- [ ] JWT secret in backend matches: `src/main/resources/application.properties`
- [ ] User still exists in database

### Quick Fix
```bash
# 1. Clear auth data
# F12 → Application → Local Storage → Delete authToken and user

# 2. Logout completely
# Clear all local storage

# 3. Login again
# Navigate to http://localhost:5173/login

# 4. Verify token with curl
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"customer@vehiclerental.com","password":"customer123"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/bookings
```

---

## 🔴 Issue: Page Not Loading / Blank Screen

### Symptom
```
White blank page
Nothing renders
Page shows error
```

### Checklist
- [ ] Frontend is running: `npm run dev` shows no errors
- [ ] Backend is running: `http://localhost:8080/api/vehicles` returns data
- [ ] URL is correct: `http://localhost:5173`
- [ ] Browser console has no errors: F12 → Console
- [ ] API responses are valid JSON (check Network tab)
- [ ] React components are importing correctly
- [ ] No 404 errors in Network tab

### Quick Fix
```bash
# 1. Check console for errors
# F12 → Console → Look for red errors

# 2. Check Network tab
# F12 → Network → Reload page → See all requests

# 3. Restart frontend
# Ctrl+C in terminal
# npm run dev

# 4. Hard refresh browser
# Ctrl+Shift+R or Cmd+Shift+R

# 5. Clear browser cache
# F12 → Application → Clear All
```

---

## 🔴 Issue: Slow Performance / Timeouts

### Symptom
```
API requests timing out
Page loading slowly
Transactions taking too long
```

### Checklist
- [ ] Database connection is stable (check MySQL)
- [ ] No other heavy processes running
- [ ] API response is reasonable (< 2 seconds)
- [ ] Database has sufficient indexes:
  ```sql
  USE vehicle_rental_db;
  SHOW INDEXES FROM users;
  SHOW INDEXES FROM bookings;
  ```
- [ ] Connection pool is configured:
  ```properties
  spring.datasource.hikari.maximum-pool-size=10
  ```
- [ ] No N+1 query problems (check logs)

### Quick Fix
```bash
# 1. Restart backend and frontend
# This clears any state issues

# 2. Check database performance
mysql -u root -p
SHOW PROCESSLIST;  # Check for long-running queries

# 3. Monitor system resources
# Windows: Task Manager
# Mac: Activity Monitor
# Linux: top

# 4. Enable query logging for debugging
# application.properties:
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

---

## 🔴 Issue: Payment Processing Fails

### Symptom
```
Payment error
Transaction failed
Amount calculation wrong
```

### Checklist
- [ ] Booking exists and is confirmed
- [ ] Booking amount matches expected (days × daily_rate × 1.18)
- [ ] Payment method is valid
- [ ] User has sufficient "balance" (simulation only)
- [ ] Backend payment endpoint is working:
  ```bash
  curl -X POST http://localhost:8080/api/payments \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"bookingId":1,"amount":295.0,"paymentMethod":"CREDIT_CARD"}'
  ```

### Quick Fix
```sql
-- Check booking details
SELECT * FROM bookings WHERE id = 1;

-- Check payment details
SELECT * FROM payments WHERE booking_id = 1;

-- Recalculate manually
SELECT DATEDIFF(end_date, start_date) as days,
       daily_rate,
       (DATEDIFF(end_date, start_date) * daily_rate) as subtotal,
       (DATEDIFF(end_date, start_date) * daily_rate * 0.18) as tax
FROM bookings WHERE id = 1;
```

---

## 🟢 General Diagnostics

### Run These Commands
```bash
# 1. Check all services
java -version
mvn --version
mysql --version
node --version
npm --version

# 2. Verify ports
# Windows
netstat -ano | findstr :8080
netstat -ano | findstr :5173
netstat -ano | findstr :3306

# Mac/Linux
lsof -i :8080
lsof -i :5173
lsof -i :3306

# 3. Test connectivity
ping localhost
curl http://localhost:8080/api/vehicles
curl http://localhost:5173

# 4. Test database
mysql -u root -p
SHOW DATABASES;
USE vehicle_rental_db;
SHOW TABLES;
SELECT COUNT(*) FROM users;
```

---

## 📋 Issue Report Template

If issue persists, gather this information:

```
Title: [Describe issue in 5 words]

Environment:
- Java version: [output of java -version]
- Maven version: [output of mvn --version]
- MySQL version: [output of mysql --version]
- Node version: [output of node --version]
- Operating System: [Windows/Mac/Linux]

Steps to Reproduce:
1. [First step]
2. [Second step]
3. [What goes wrong]

Expected Result:
[What should happen]

Actual Result:
[What actually happened]

Error Messages:
[Copy exact error message]

Log Output:
[Backend/Frontend logs]

Screenshots:
[If applicable]

Additional Info:
[Anything else relevant]
```

---

## 🆘 Still Having Issues?

1. **Review Logs Carefully**
   - Backend logs in terminal
   - Browser console (F12)
   - Network tab for API calls

2. **Check Documentation**
   - INSTALLATION_GUIDE.md for setup
   - API_TESTING.md for API issues
   - COMPLETE_GUIDE.md for overview

3. **Verify Configuration**
   - application.properties (backend)
   - .env (frontend)
   - Database credentials

4. **Restart Everything**
   ```bash
   # Terminal 1: Backend
   mvn clean install
   mvn spring-boot:run
   
   # Terminal 2: Frontend
   cd frontend
   npm install
   npm run dev
   ```

5. **Nuclear Option**
   ```bash
   # Delete and recreate everything
   # Backend
   mvn clean install
   mvn spring-boot:run
   
   # Frontend
   rm -rf node_modules
   npm install
   npm run dev
   
   # Database
   mysql -u root -p
   DROP DATABASE vehicle_rental_db;
   CREATE DATABASE vehicle_rental_db;
   # Then restart backend
   ```

---

**Remember:** Most issues are related to services not running or incorrect configuration. Always verify prerequisites first!
