# System Verification Checklist

Use this guide to verify your Vehicle Rental System is working correctly.

---

## Pre-Flight Checks (Before Starting)

### Java & Maven
```bash
# Check Java version (11+)
java -version

# Check Maven version (3.6+)
mvn -version
```

✓ Both should show version numbers without errors

### Node.js & npm
```bash
# Check Node version
node -v

# Check npm version
npm -v
```

✓ Both should show version numbers

### MySQL
```bash
# Try to connect
mysql -u root -p
# Enter your password

# In MySQL prompt:
SHOW DATABASES;
EXIT;
```

✓ Should show list of databases

---

## Step 1: Database Verification

### Create Database
```bash
mysql -u root -p
CREATE DATABASE vehicle_rental_db;
USE vehicle_rental_db;
SHOW TABLES;  # Should be empty
EXIT;
```

✓ Database created successfully

---

## Step 2: Backend Startup Verification

### Terminal 1: Start Backend

```bash
cd /path/to/project
mvn clean install
mvn spring-boot:run
```

**Look for these messages in console:**
```
[main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port(s): 8080
[main] c.v.VehicleRentalApplication             : Started VehicleRentalApplication
```

✓ Backend started successfully

### Verify Backend is Responding

**Open another terminal and run:**
```bash
# Test if backend is running
curl http://localhost:8080/vehicles
```

✓ Should return JSON with vehicles array:
```json
{
  "success": true,
  "message": "Vehicles retrieved successfully",
  "data": [...]
}
```

### Verify Test Data Created

```bash
mysql -u root -p vehicle_rental_db
SELECT COUNT(*) as user_count FROM users;
SELECT COUNT(*) as vehicle_count FROM vehicles;
EXIT;
```

✓ Should show:
- users: 2 (admin + customer)
- vehicles: 6 (sample vehicles)

---

## Step 3: Frontend Startup Verification

### Terminal 2: Start Frontend

```bash
cd /path/to/project/frontend
npm install  # Only needed first time
npm run dev
```

**Look for this message:**
```
Local:   http://localhost:5173/
```

✓ Frontend started successfully

---

## Step 4: Browser Verification

### Open Browser

Navigate to: `http://localhost:5173`

✓ **You should see:**
- Navigation bar with "VehicleRental" logo
- Welcome heading
- Login and Register buttons
- No error messages in console

### Check Browser Console

Open DevTools (F12) → Console tab

✓ **Should see:**
- No error messages
- "[v0]" debug logs showing API calls
- No CORS errors

---

## Step 5: Feature Verification

### Test 1: View Vehicles (No Login)

1. Click "Vehicles" in navbar
2. Wait for vehicles to load

✓ **Should see:**
- "Available Vehicles" heading
- 6 vehicle cards listed
- Vehicle details (name, type, price)
- Filter dropdown

### Test 2: User Registration

1. Click "Register" button
2. Enter test data:
   - Email: `test@example.com`
   - Password: `test123456`
   - Confirm: `test123456`
3. Click "Create Account"

✓ **Should see:**
- "Registration successful" message
- Redirect to login page

### Test 3: User Login

1. On login page, enter:
   - Email: `customer@vehiclerental.com`
   - Password: `customer123`
2. Click "Login"

✓ **Should see:**
- Redirect to home page
- Navbar shows "My Bookings" and logout button
- Email displayed in navbar

### Test 4: Make a Booking

1. Click "Browse Vehicles" button
2. Click on a vehicle
3. Select dates in the calendar
4. Click "Book Now"

✓ **Should see:**
- Vehicle details page loads
- Date picker appears
- "Book Now" button clickable
- Booking summary shows calculated total with 18% GST

### Test 5: Process Payment

1. After booking, click "Continue to Payment"
2. Fill payment details:
   - Card: 4532015112830366
   - Expiry: 12/25
   - CVV: 123
3. Click "Pay Now"

✓ **Should see:**
- "Payment processed successfully" message
- Invoice displayed

### Test 6: View Invoice

1. Click on an invoice link
2. See invoice details

✓ **Should see:**
- Invoice number
- Vehicle details
- Dates and amount
- GST breakdown
- Print button

### Test 7: View Bookings

1. Click "My Bookings" in navbar
2. See list of bookings

✓ **Should see:**
- All bookings listed
- Status, dates, amount
- Can cancel bookings
- Can view invoice

### Test 8: Admin Access

1. Logout (click Logout button)
2. Login with admin:
   - Email: `admin@vehiclerental.com`
   - Password: `admin123`
3. Click "Admin" in navbar

✓ **Should see:**
- Admin Dashboard with statistics
- Total users, vehicles, bookings
- Revenue information
- Charts and metrics

### Test 9: Admin Vehicle Management

1. On admin page, go to "Vehicles" tab
2. Try to add/edit/delete vehicles

✓ **Should see:**
- Vehicle management form
- Ability to add new vehicles
- Edit existing vehicles
- Delete vehicles

---

## Step 6: Database Verification After Testing

```bash
mysql -u root -p vehicle_rental_db

# Check if test data was created
SELECT * FROM users;
SELECT * FROM bookings;
SELECT * FROM payments;

EXIT;
```

✓ Should show records from your testing

---

## Network Verification

### Check API Endpoints

Test each endpoint with curl:

```bash
# Get all vehicles (no auth needed)
curl http://localhost:8080/vehicles

# Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"customer@vehiclerental.com","password":"customer123"}'

# Get user bookings (requires token from login)
curl -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/bookings

# Get admin stats (requires admin token)
curl -H "Authorization: Bearer ADMIN_TOKEN" \
  http://localhost:8080/admin/stats
```

✓ All should return JSON responses with status 200 or appropriate error codes

---

## Performance Baseline

Time these operations (should be fast):

| Operation | Expected Time |
|-----------|---|
| Load vehicles list | < 1 second |
| Login | < 2 seconds |
| Make booking | < 2 seconds |
| Process payment | < 3 seconds |
| Load dashboard | < 2 seconds |

✓ If slower, check database connection

---

## Common Issues & Quick Fixes

### Issue: "Cannot connect to localhost:8080"
**Fix:** Make sure backend is running: `mvn spring-boot:run`

### Issue: "Cannot connect to localhost:5173"
**Fix:** Make sure frontend is running: `npm run dev` in frontend folder

### Issue: "Page shows 404"
**Fix:** Backend might not be running. Check ports are correct:
- Backend: 8080
- Frontend: 5173
- MySQL: 3306

### Issue: "No vehicles showing"
**Fix:** Check backend console for database errors. Restart backend.

### Issue: "Login fails"
**Fix:** Check user exists in database. Try pre-created accounts first.

### Issue: "CORS error in console"
**Fix:** Verify both frontend and backend are running. Restart both.

---

## Final Verification Summary

**All Checks Passed?**

✓ Database created and populated
✓ Backend running on port 8080
✓ Frontend running on port 5173
✓ Can view vehicles without login
✓ Can register new user
✓ Can login with existing user
✓ Can make booking
✓ Can process payment
✓ Can view invoice
✓ Can access admin dashboard
✓ Can manage vehicles as admin

**If all ✓:** Your system is fully functional and ready to use!

---

## Next Steps

1. **Customize**: Modify UI in `frontend/src/`
2. **Add Features**: Create new endpoints in controllers
3. **Deploy**: Use this guide for your hosting platform
4. **Scale**: Optimize database and API for production

**Congratulations! Your Vehicle Rental System is ready!** 🎉
