# Fix 404 Error - Complete Troubleshooting Guide

## The Problem
You're seeing "404 Page could not be found" when opening http://localhost:5173

## Solution Overview
The 404 error means the frontend is running but the backend isn't. Follow the steps below.

---

## QUICK FIX (5 Minutes)

### Step 1: Create Database
Open command prompt/terminal and run:
```bash
mysql -u root -p
```
Password: `root` (or your MySQL password)

Then type:
```sql
CREATE DATABASE vehicle_rental_db;
exit;
```

### Step 2: Start Backend
In the project root folder, open a new terminal and run:
```bash
mvn spring-boot:run
```

**Wait for this message:**
```
Started VehicleRentalApplication in X.XXX seconds
```

### Step 3: Start Frontend
In a different terminal, go to frontend folder:
```bash
cd frontend
npm install
npm run dev
```

### Step 4: Test Connection
Open browser and go to:
```
http://localhost:5173/test
```

**You should see: "Backend: CONNECTED - Backend is running!"**

If you see this ✓, then go to http://localhost:5173 and you're done!

---

## DETAILED TROUBLESHOOTING

### Issue 1: "ERROR: Maven is not installed"

**Solution:**
1. Download Maven from: https://maven.apache.org/download.cgi
2. Extract to a folder (e.g., `C:\apache-maven`)
3. Add to System Environment Variables:
   - Add new variable: `MAVEN_HOME = C:\apache-maven`
   - Edit PATH and add: `%MAVEN_HOME%\bin`
4. Restart terminal and try again

**Test:** Run `mvn --version`

---

### Issue 2: "ERROR: MySQL Server not found"

**Solution:**
1. Make sure MySQL is installed and running
   - Windows: MySQL should be running as a service
   - Mac: `brew services start mysql` or check System Preferences
   - Linux: `sudo service mysql start`

2. Test connection:
   ```bash
   mysql -u root -p
   ```
   
3. If password doesn't work, reset it:
   - Windows: Search "Services" → find MySQL → restart
   - Mac/Linux: Follow MySQL reset password guide

**If using different username/password:**
Edit `/src/main/resources/application.properties`:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

---

### Issue 3: "Backend starts but Frontend shows 404"

**Check Backend is actually running:**
1. Open browser and go to: `http://localhost:8080/health`
2. You should see JSON response: `{"status":"UP",...}`

**If you see the JSON:**
- The backend is running ✓
- The problem is frontend → backend communication
- Try: Clear browser cache (Ctrl+Shift+Delete) and refresh

**If you DON'T see JSON:**
- Backend is not running
- Check the terminal running `mvn spring-boot:run`
- Look for errors starting with "ERROR"

**Common Backend Errors:**

**Error: "Address already in use"**
- Port 8080 is being used by another application
- Solution: Kill the process or use different port
  - Windows: `netstat -ano | findstr :8080`
  - Mac/Linux: `lsof -i :8080`

**Error: "Unknown database 'vehicle_rental_db'"**
- MySQL database wasn't created
- Solution: Run this in MySQL:
  ```sql
  CREATE DATABASE vehicle_rental_db;
  ```

**Error: "Access denied for user 'root'"**
- MySQL password is wrong
- Solution: Edit `application.properties` with correct password

---

### Issue 4: "Frontend won't start (npm error)"

**Solution:**
1. Clear npm cache:
   ```bash
   npm cache clean --force
   ```

2. Delete node_modules and try again:
   ```bash
   cd frontend
   rm -rf node_modules  (Mac/Linux)
   rmdir /s node_modules (Windows)
   npm install
   npm run dev
   ```

---

### Issue 5: "Port 5173 is already in use"

**Kill the process using the port:**

**Windows:**
```bash
netstat -ano | findstr :5173
taskkill /PID <PID> /F
```

**Mac/Linux:**
```bash
lsof -i :5173
kill -9 <PID>
```

Or use a different port:
Edit `frontend/vite.config.js`:
```javascript
server: {
  port: 3000,  // Change to any unused port
  host: 'localhost'
}
```

---

### Issue 6: "CORS Error in Console"

**You'll see error like:**
```
Access to XMLHttpRequest at 'http://localhost:8080/vehicles' 
from origin 'http://localhost:5173' has been blocked by CORS policy
```

**Solution:** This shouldn't happen - we already fixed CORS. But if it does:

Make sure backend `application.properties` has:
```properties
spring.web.cors.allowed-origins=http://localhost:5173,http://localhost:3000
spring.web.cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS
spring.web.cors.allowed-headers=*
```

Then restart the backend.

---

## AUTOMATED STARTUP SCRIPTS

### Windows Users:
Double-click `run.bat` in the project folder
- Opens two windows automatically
- Starts backend in one, frontend in the other
- Opens http://localhost:5173/test automatically

### Mac/Linux Users:
```bash
chmod +x run.sh
./run.sh
```
- Automatically starts both backend and frontend
- Shows status in one terminal

---

## VERIFY EVERYTHING WORKS

### Test 1: Backend Health Check
Go to: `http://localhost:8080/health`
Should see: `{"status":"UP",...}`

### Test 2: Frontend Test Page
Go to: `http://localhost:5173/test`
Should see: `Backend: CONNECTED - Backend is running!`

### Test 3: Public Vehicles Page (No login needed)
Go to: `http://localhost:5173/vehicles`
Should see: Vehicle list from database

### Test 4: Login
Go to: `http://localhost:5173/login`
Use: `customer@vehiclerental.com` / `customer123`
Should see: Home page with "My Bookings" in navbar

### Test 5: Admin Login
Use: `admin@vehiclerental.com` / `admin123`
Should see: "Admin Dashboard" in navbar

---

## STILL NOT WORKING?

### Check ALL 3 Services are Running

Open 3 terminals and check:

**Terminal 1 (Backend):**
```bash
# Should show: Started VehicleRentalApplication
mvn spring-boot:run
```

**Terminal 2 (MySQL):**
```bash
# Should show: Connection successful (or similar)
mysql -u root -p -e "SELECT VERSION();"
```

**Terminal 3 (Frontend):**
```bash
cd frontend
npm run dev
# Should show: VITE v... ready in X ms
```

### Check Browser Console
Press F12 → Console tab → look for red errors

### Check Terminal Output
- Backend terminal: Look for ERROR messages
- Frontend terminal: Look for error messages

### Nuclear Option - Clean Start
```bash
# Backend
mvn clean
mvn spring-boot:run

# Frontend (in new terminal)
cd frontend
rm -rf node_modules package-lock.json
npm install
npm run dev
```

---

## CONFIGURATION CHECKLIST

- [ ] MySQL installed and running on port 3306
- [ ] Database `vehicle_rental_db` created
- [ ] Backend MySQL user: `root`
- [ ] Backend MySQL password: `root`
- [ ] Maven installed and working
- [ ] Node.js and npm installed
- [ ] Port 8080 free (backend)
- [ ] Port 5173 free (frontend)
- [ ] Backend started with `mvn spring-boot:run`
- [ ] Frontend started with `npm run dev`
- [ ] http://localhost:8080/health returns JSON
- [ ] http://localhost:5173/test shows "CONNECTED"

---

## DEFAULT CREDENTIALS

| Role | Email | Password |
|------|-------|----------|
| Customer | customer@vehiclerental.com | customer123 |
| Admin | admin@vehiclerental.com | admin123 |

These are auto-created when the backend starts for the first time.

---

## STILL STUCK?

Check the following files for clues:
1. Check browser console (F12)
2. Check backend terminal output
3. Check frontend terminal output
4. Check MySQL is running: `mysql -u root -p -e "SHOW DATABASES;"`
5. Check database exists: `SELECT * FROM mysql.db WHERE Db='vehicle_rental_db';`

---

## Contact

If you've tried everything above and still have issues:
1. Take a screenshot of the error message
2. Check the terminal output for error logs
3. Verify all 3 services (MySQL, Backend, Frontend) are running
4. Try the Nuclear Option - Clean Start section above
