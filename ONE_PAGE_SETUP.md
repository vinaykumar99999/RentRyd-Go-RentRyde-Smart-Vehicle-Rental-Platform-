# One Page Setup Guide - Vehicle Rental System

## Prerequisites (Install These First)
- **MySQL**: https://www.mysql.com/downloads/
- **Maven**: https://maven.apache.org/download.cgi
- **Node.js**: https://nodejs.org/

## 3 Terminal Windows Setup (5 minutes)

### Terminal 1: MySQL
```bash
mysql -u root -p
CREATE DATABASE vehicle_rental_db;
exit;
```
Then keep MySQL running. That's it for Terminal 1.

### Terminal 2: Backend
```bash
# In project root folder
mvn spring-boot:run

# Wait for: "Started VehicleRentalApplication"
# Leave this running
```

### Terminal 3: Frontend
```bash
# In project root folder
cd frontend
npm install
npm run dev

# Opens http://localhost:5173
```

## Test It Works
1. Go to: `http://localhost:5173/test`
2. See: "Backend: CONNECTED - Backend is running!" ✓

## Now You Can:
- **Public**: http://localhost:5173 (Home)
- **Login**: Use `customer@vehiclerental.com` / `customer123`
- **Admin**: Use `admin@vehiclerental.com` / `admin123`
- **Backend API**: http://localhost:8080/health

## Windows Users - Easier Way
Double-click `run.bat` in project folder (starts everything automatically)

## Mac/Linux Users - Easier Way
```bash
chmod +x run.sh
./run.sh
```

## If 404 Error Persists
1. Make sure MySQL is running (check Terminal 1)
2. Make sure backend shows "Started VehicleRentalApplication" (check Terminal 2)
3. Clear browser cache: Ctrl+Shift+Delete
4. Refresh the page: Ctrl+Shift+R
5. If still broken, read: `FIX_404_ERROR.md`

## Default Test Account
**Email:** customer@vehiclerental.com
**Password:** customer123

## Project Structure
```
/src/main/java/com/vehiclerental/     ← Backend (Java)
/frontend/src/                          ← Frontend (React)
/src/main/resources/                    ← Database schema
```

## 3 Running Services
| Service | Port | Status URL |
|---------|------|-----------|
| Frontend (React) | 5173 | http://localhost:5173 |
| Backend (Java) | 8080 | http://localhost:8080/health |
| MySQL Database | 3306 | localhost:3306 |

## Troubleshooting
See `FIX_404_ERROR.md` for detailed troubleshooting

## Key Endpoints
- `GET  /health` → Backend health
- `GET  /vehicles` → List all vehicles
- `POST /auth/login` → Login (public)
- `POST /auth/register` → Register (public)
- `POST /bookings` → Create booking (needs login)
- `GET  /admin/stats` → Admin stats (admin only)

---
**That's it! Follow the 3 Terminal Windows Setup above.**
