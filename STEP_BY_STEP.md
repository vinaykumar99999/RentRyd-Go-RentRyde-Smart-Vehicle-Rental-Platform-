# Step-by-Step Complete Guide

## Architecture Diagram
```
Your Computer
├── Terminal 1: MySQL (Port 3306)
│   └── Database: vehicle_rental_db
├── Terminal 2: Backend (Port 8080)
│   └── Java Spring Boot API
│       ├── /health
│       ├── /auth/*
│       ├── /vehicles/*
│       └── /bookings/*
└── Terminal 3: Frontend (Port 5173)
    └── React App
        └── Calls Backend API
```

## Step 1: Install Prerequisites

### Check if Already Installed
```bash
java -version          # Should show Java 11+
mvn --version          # Should show Maven 3.6+
node --version         # Should show Node 16+
mysql --version        # Should show MySQL 5.7+
```

### If Missing:
- **Java**: https://www.oracle.com/java/technologies/downloads/
- **Maven**: https://maven.apache.org/download.cgi
- **Node.js**: https://nodejs.org/
- **MySQL**: https://www.mysql.com/downloads/

---

## Step 2: Create Database

### Option A: Using Command Line
```bash
mysql -u root -p
```
Password: `root` (or your password)

```sql
CREATE DATABASE vehicle_rental_db;
SHOW DATABASES;  -- Should list your new database
exit;
```

### Option B: Using MySQL Workbench
1. Open MySQL Workbench
2. Click + to create new connection
3. Run:
```sql
CREATE DATABASE vehicle_rental_db;
```

**Verify:** Database should be created ✓

---

## Step 3: Open 3 Terminal Windows

### Setup on Windows
- Press `Win + R`
- Type `cmd` → Enter (opens Command Prompt)
- Open 2 more with Ctrl+N
- Arrange so you can see all 3

### Setup on Mac
- Press `Cmd + Space`
- Type `terminal` → Enter
- Open 2 more with Cmd+N
- Arrange side by side

### Setup on Linux
- Press `Ctrl + Alt + T`
- Open 2 more with same shortcut
- Use `tmux` or arrange windows

---

## Step 4: Terminal 2 - Start Backend

In Terminal 2:
```bash
cd /path/to/vehicle-rental-project
mvn spring-boot:run
```

**Wait for these lines to appear:**
```
[INFO] Starting VehicleRentalApplication...
[INFO] Started VehicleRentalApplication in 12.345 seconds
```

**If you see "Started"** ✓ Backend is ready!

**If you see error:**
- Check MySQL is running
- Check database was created
- Check MySQL password matches application.properties

Leave this window open and running!

---

## Step 5: Terminal 3 - Start Frontend

In Terminal 3:
```bash
cd /path/to/vehicle-rental-project/frontend
npm install
npm run dev
```

**You should see:**
```
VITE v4.x.x ready in 123 ms

➜  Local:   http://localhost:5173/
➜  Press q to quit
```

**If you see "ready in"** ✓ Frontend is running!

**If error about npm:**
- Windows: Install Node.js from nodejs.org
- Mac: `brew install node`
- Linux: `apt-get install nodejs npm`

Leave this window running!

---

## Step 6: Test Everything Works

### Test 1: Backend Health Check
Open browser, go to: `http://localhost:8080/health`

You should see JSON:
```json
{
  "status": "UP",
  "message": "Vehicle Rental API is running",
  "timestamp": 1234567890
}
```

**If you see this** ✓ Backend is responding!

**If you see "Connection refused":**
- Backend isn't running (check Terminal 2)
- Wait 10 seconds and try again

### Test 2: Frontend Test Page
Open browser, go to: `http://localhost:5173/test`

You should see:
```
Frontend: ✓ Running
Backend: CONNECTED - Backend is running!
```

**If you see "CONNECTED"** ✓ Everything works!

**If you see "DISCONNECTED":**
- Backend isn't running
- Or backend isn't responding to requests
- Check Terminal 2 for errors

### Test 3: View Vehicles
Go to: `http://localhost:5173/vehicles`

You should see:
- List of vehicles from database
- Names, types, prices

**If you see vehicle list** ✓ Full system working!

### Test 4: Login
Go to: `http://localhost:5173/login`

Use these credentials:
```
Email: customer@vehiclerental.com
Password: customer123
```

Should show: Home page with "My Bookings" in navbar

**If you can login** ✓ Full system working!

---

## Step 7: All 3 Services Should Look Like This

### Terminal 1 (MySQL)
```
✓ Running (minimized or in background)
Can check with: mysql -u root -p -e "SHOW DATABASES;"
```

### Terminal 2 (Backend)
```
[INFO] Started VehicleRentalApplication in 12.345 seconds
[INFO] Tomcat started on port(s): 8080 (http)
⬅️ LEAVE RUNNING
```

### Terminal 3 (Frontend)
```
VITE v4.x.x ready in 123 ms
➜  Local:   http://localhost:5173/
⬅️ LEAVE RUNNING
```

---

## Full Feature Testing

### As Customer (customer123)
1. [x] Go to `/` (Home page)
2. [x] Go to `/vehicles` (Browse vehicles)
3. [x] Click on a vehicle
4. [x] Try to book (need login)
5. [x] Login with customer@vehiclerental.com
6. [x] Go to `/my-bookings` (Your bookings)
7. [x] Create new booking
8. [x] View invoice
9. [x] Cancel booking

### As Admin (admin123)
1. [x] Login with admin@vehiclerental.com
2. [x] Go to `/admin/dashboard` (Admin dashboard)
3. [x] Go to `/admin/vehicles` (Manage vehicles)
4. [x] Add new vehicle
5. [x] Edit vehicle
6. [x] View all bookings
7. [x] View reports/statistics

---

## If Something Goes Wrong

### Issue: 404 Error
**Solution:** 
- Backend not running (check Terminal 2)
- Or backend crashed (look for ERROR in Terminal 2)
- Or MySQL not running

### Issue: "Cannot connect to database"
**Solution:**
- MySQL not running
- Database not created
- Wrong password (edit application.properties)

### Issue: "CORS Error" in browser console
**Solution:**
- Backend needs to restart after config changes
- Kill Terminal 2 (Ctrl+C) and run `mvn spring-boot:run` again

### Issue: "Port 8080 already in use"
**Solution:**
- Something else is using port 8080
- Windows: `netstat -ano | findstr :8080`
- Kill that process or change application.properties port

### Issue: npm install fails
**Solution:**
- Delete `node_modules` folder
- Delete `package-lock.json`
- Run `npm install` again

---

## Credentials Reference

### Customer Account
```
Email: customer@vehiclerental.com
Password: customer123
```

### Admin Account
```
Email: admin@vehiclerental.com  
Password: admin123
```

These are auto-created when backend starts.

---

## API Endpoints Reference

**Public Endpoints (no login):**
- `GET /health` - Health check
- `GET /` - API info
- `GET /vehicles` - List all vehicles
- `GET /vehicles/{id}` - Get vehicle details
- `POST /auth/register` - Register new user
- `POST /auth/login` - Login

**Customer Endpoints (need login):**
- `POST /bookings` - Create booking
- `GET /bookings` - Your bookings
- `GET /bookings/{id}` - Booking details
- `PUT /bookings/{id}` - Update booking
- `DELETE /bookings/{id}` - Cancel booking
- `GET /payments/invoice/{id}` - Download invoice

**Admin Endpoints (admin only):**
- `GET /admin/stats` - Statistics
- `GET /admin/bookings` - All bookings
- `POST /vehicles` - Add vehicle
- `PUT /vehicles/{id}` - Edit vehicle
- `DELETE /vehicles/{id}` - Delete vehicle
- `GET /admin/reports` - Reports

---

## Quick Restart If Something Crashes

### Restart Backend
Terminal 2:
```bash
# Press Ctrl+C to stop
# Then run again:
mvn spring-boot:run
```

### Restart Frontend
Terminal 3:
```bash
# Press Ctrl+C to stop
# Then run again:
npm run dev
```

### Restart Everything
1. Ctrl+C in Terminal 2 (backend)
2. Ctrl+C in Terminal 3 (frontend)
3. Check MySQL still running
4. Run backend again
5. Run frontend again

---

## What's Running Where

| What | Where | Port | Access |
|-----|-------|------|--------|
| Frontend Website | http://localhost:5173 | 5173 | Your browser |
| Backend API | http://localhost:8080 | 8080 | Frontend + Postman |
| Database | localhost:3306 | 3306 | MySQL client |

---

## Still Stuck?

1. Read `FIX_404_ERROR.md` for detailed troubleshooting
2. Check ALL 3 Terminal windows are running and show no RED errors
3. Try the "Nuclear Option - Clean Start" section in FIX_404_ERROR.md
4. Verify MySQL is running with: `mysql -u root -p -e "SELECT VERSION();"`

---

That's it! The system should now be fully working.
