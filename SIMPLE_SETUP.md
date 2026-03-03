# Vehicle Rental System - Simple Setup Guide

## Prerequisites
- Java JDK 11 or higher
- MySQL Server
- Node.js and npm
- Maven

## Step 1: Create Database
```bash
mysql -u root -p

# Inside MySQL:
CREATE DATABASE vehicle_rental_db;
EXIT;
```

## Step 2: Start Backend (Keep this terminal open)
```bash
# From project root directory
mvn clean install
mvn spring-boot:run
```

You should see: **"Started VehicleRentalApplication in X.XXX seconds"**

## Step 3: Start Frontend (Keep this terminal open)
```bash
# From project root directory - open NEW terminal
cd frontend
npm install
npm run dev
```

You should see: **"Local: http://localhost:5173/"**

## Step 4: Open Application
Click this link or open in browser: **http://localhost:5173**

You should see the Vehicle Rental System landing page with buttons to:
- Browse Vehicles
- Login
- Register

## Test Accounts (Auto-Created)

**Customer Account:**
- Email: customer@vehiclerental.com
- Password: customer123

**Admin Account:**
- Email: admin@vehiclerental.com
- Password: admin123

## Troubleshooting

### Port Already in Use
If you get "port already in use" error:
- Backend port 8080: Kill process using port 8080
- Frontend port 5173: Kill process using port 5173

### Dependencies Not Installing
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

### Database Connection Error
Make sure MySQL is running:
```bash
# Windows: Check Services
# Mac: brew services start mysql
# Linux: sudo service mysql start
```

### Backend not responding
Wait 10-15 seconds after you see "Started VehicleRentalApplication"

### No UI showing
1. Clear browser cache (Ctrl+Shift+Delete)
2. Refresh page (F5)
3. Check browser console (F12) for errors

## What to Expect

When you open http://localhost:5173 you should see:

1. **Landing Page** - Beautiful gradient background with:
   - VehicleRental System title
   - "Browse Vehicles" button
   - "Login" button
   - "Register" button
   - Why Choose Us section

2. **Click "Browse Vehicles"** - Shows list of 6 sample vehicles

3. **Click "Login"** - Login form (use test accounts above)

4. **After Login**:
   - Access "My Bookings" page
   - See Admin link if logged in as admin
   - Admin dashboard with statistics

## Full Feature List

✓ Browse vehicles without login
✓ Register new account
✓ Login with email and password
✓ Book vehicles with date range
✓ View billing with 18% GST
✓ Process payments
✓ View booking history
✓ Cancel bookings
✓ Admin dashboard with stats
✓ Admin vehicle management
✓ Admin booking management
✓ Generate invoices
✓ View revenue reports

## Services Running

| Service | Port | Status |
|---------|------|--------|
| Frontend | 5173 | http://localhost:5173 |
| Backend | 8080 | http://localhost:8080 |
| MySQL | 3306 | localhost:3306 |

## Quick Verification

### Check Backend is Running
Open in browser: http://localhost:8080/health

Should show: `{"status":"UP"}`

### Check Frontend is Running
Open in browser: http://localhost:5173

Should show: Landing page with gradient background

### Test API Connection
Go to: http://localhost:5173/test

Should show: "Backend: CONNECTED - Backend is running!"

## Files You Edited or Need to Know

- Backend: `/src/main/java/com/vehiclerental/` - All Java code
- Frontend: `/frontend/src/` - All React code
- Database: `src/main/resources/schema.sql` - Database schema
- Config: `application.properties` - Backend configuration

## Support

If something doesn't work:
1. Check all 3 services are running (2 terminal windows visible)
2. Check browser console for errors (F12)
3. Check MySQL database exists: `SHOW DATABASES;`
4. Check backend logs for errors
5. Try clearing browser cache and refreshing

## Done!

Your system is now running. Enjoy booking vehicles!
