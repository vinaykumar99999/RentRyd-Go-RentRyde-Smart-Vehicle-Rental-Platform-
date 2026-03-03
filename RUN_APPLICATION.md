# Running the Vehicle Rental System

## Prerequisites

- Java 11 or higher
- MySQL Server running
- Node.js and npm installed
- Maven installed

---

## Step 1: Database Setup

### Create MySQL Database

Open MySQL command line or MySQL Workbench and run:

```sql
CREATE DATABASE vehicle_rental_db;
USE vehicle_rental_db;
```

**Done!** The application will auto-create tables via JPA.

---

## Step 2: Start the Backend (Java Spring Boot)

### Option A: Using Maven

```bash
# In project root (where pom.xml is)
mvn clean install
mvn spring-boot:run
```

### Option B: Using IDE

1. Open the project in IntelliJ IDEA or Eclipse
2. Right-click on `VehicleRentalApplication.java`
3. Select "Run"

**Expected Output:**
```
Started VehicleRentalApplication in X.XXX seconds
```

**Backend is running at:** `http://localhost:8080`

---

## Step 3: Start the Frontend (React)

```bash
# In the frontend folder
cd frontend
npm install
npm run dev
```

**Expected Output:**
```
  Local:   http://localhost:5173/
```

**Open browser:** Go to `http://localhost:5173`

---

## Step 4: Test the Application

### Auto-Created Test Accounts

When the application starts, it automatically creates two test users:

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@vehiclerental.com | admin123 |
| Customer | customer@vehiclerental.com | customer123 |

Also includes 6 sample vehicles for testing.

### Testing Workflow

1. **Homepage:** Open `http://localhost:5173`
2. **Browse Vehicles:** Click "Vehicles" (no login needed)
3. **Login:** Click "Login" and use customer account
4. **Make Booking:** Select a vehicle and create booking
5. **Pay:** Process payment and view invoice
6. **Admin:** Login with admin account to see admin dashboard

---

## Troubleshooting

### Issue: "404 Page not found" on Frontend

**Solution 1:** Ensure backend is running
```bash
# Check if backend is running
curl http://localhost:8080/vehicles
# Should return JSON data
```

**Solution 2:** Clear browser cache and reload
- Press Ctrl+Shift+Delete (Windows) or Cmd+Shift+Delete (Mac)
- Clear all cache
- Reload page

**Solution 3:** Check console for errors
- Open browser DevTools (F12)
- Go to Console tab
- Look for error messages
- Look for "[v0]" debug logs

### Issue: "Cannot GET /vehicles" (No data loading)

**Check:** Backend database connection
```bash
# Verify MySQL is running
mysql -u root -p
# Enter password
# If no connection error, MySQL is working
```

### Issue: "CORS Error" in Console

**Solution:** Backend CORS is properly configured, ensure:
1. Backend is running on port 8080
2. Frontend is running on port 5173
3. Backend started AFTER database was created

---

## Port Reference

| Service | Port | URL |
|---------|------|-----|
| Frontend (React) | 5173 | http://localhost:5173 |
| Backend (Spring Boot) | 8080 | http://localhost:8080 |
| MySQL | 3306 | localhost:3306 |

---

## File Locations

```
/vercel/share/v0-project/
├── pom.xml                          (Backend config)
├── frontend/
│   ├── package.json                 (Frontend config)
│   ├── .env                         (Frontend env vars)
│   └── src/
│       ├── App.jsx                  (Main React app)
│       └── pages/                   (All pages)
├── src/main/java/com/vehiclerental/
│   ├── VehicleRentalApplication.java (Main Spring Boot app)
│   ├── controller/                  (API endpoints)
│   ├── service/                     (Business logic)
│   └── model/                       (Database entities)
└── src/main/resources/
    ├── application.properties       (Backend config)
    └── schema.sql                   (Database schema)
```

---

## Common Commands

### Stop Services

```bash
# To stop frontend: Press Ctrl+C in terminal
# To stop backend: Press Ctrl+C in terminal
```

### Restart After Changes

```bash
# For backend Java changes:
# 1. Stop backend (Ctrl+C)
# 2. Recompile: mvn clean install
# 3. mvn spring-boot:run

# For frontend React changes:
# Hot reload is automatic - just save the file
```

### Reset Database

```bash
# Drop and recreate database
mysql -u root -p
DROP DATABASE vehicle_rental_db;
CREATE DATABASE vehicle_rental_db;
EXIT;

# Then restart the backend
# It will auto-create tables and sample data
```

---

## Success Indicators

### Backend Running Successfully
- Console shows "Started VehicleRentalApplication"
- Can access `http://localhost:8080/vehicles` in browser
- Returns JSON with vehicles list

### Frontend Running Successfully
- Console shows "Local: http://localhost:5173"
- Can load `http://localhost:5173` in browser
- Navbar and Home page visible
- No console errors

### Full System Working
- Can click "Login"
- Can enter credentials
- Can browse vehicles
- Can create booking
- Can see admin dashboard

---

## Next Steps

1. **Customize:** Edit pages in `frontend/src/pages/`
2. **Add Features:** Create new controllers in `src/main/java/com/vehiclerental/controller/`
3. **Database:** Modify entities in `src/main/java/com/vehiclerental/model/`
4. **Deploy:** Follow your hosting platform's guide (AWS, Azure, Heroku, Vercel)

---

## Getting Help

If you encounter issues:
1. Check the console logs (both browser and terminal)
2. Look for "[v0]" debug messages
3. Verify all services are running on correct ports
4. Check the TROUBLESHOOTING_CHECKLIST.md file

**All systems ready to go!** 🚀
