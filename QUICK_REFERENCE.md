# Vehicle Rental System - Quick Reference Card

## 🚀 One-Command Setup

```bash
# Terminal 1: Backend
mvn clean install && mvn spring-boot:run

# Terminal 2: Frontend
cd frontend && npm install && npm run dev

# Then open: http://localhost:5173
```

---

## 🔐 Default Credentials

| Role | Email | Password | Access |
|------|-------|----------|--------|
| Admin | admin@vehiclerental.com | admin123 | Dashboard, Vehicles, Reports |
| Customer | customer@vehiclerental.com | customer123 | Browse, Book, Invoice |

---

## 📍 Important URLs

| Service | URL | Purpose |
|---------|-----|---------|
| Frontend | http://localhost:5173 | User Interface |
| Backend API | http://localhost:8080/api | REST API |
| MySQL | localhost:3306 | Database |
| Vehicles | http://localhost:8080/api/vehicles | Get all vehicles |
| Admin | http://localhost:5173/admin/dashboard | Admin Panel |

---

## 🛠️ Common Commands

```bash
# Backend
mvn clean install              # Build project
mvn spring-boot:run            # Run application
mvn package                    # Create JAR
mvn clean                      # Clean build

# Frontend
npm install                    # Install dependencies
npm run dev                    # Start dev server
npm run build                  # Production build
npm run preview                # Preview build

# Database
mysql -u root -p               # Connect to MySQL
mysql -u root -p < schema.sql  # Import schema
mysqldump -u root -p db > bak  # Backup database
```

---

## 📊 API Quick Reference

### Authentication
```bash
# Register
POST /auth/register
Body: {email, password, firstName, lastName, phone, address}

# Login
POST /auth/login
Body: {email, password}

# Verify
GET /auth/verify
Header: Authorization: Bearer <token>
```

### Vehicles
```bash
# List all
GET /vehicles

# Get one
GET /vehicles/{id}

# Create (admin)
POST /vehicles
Header: Authorization: Bearer <token>
Body: {name, model, vehicleType, registrationNumber, dailyRate, ...}

# Update (admin)
PUT /vehicles/{id}
Header: Authorization: Bearer <token>

# Delete (admin)
DELETE /vehicles/{id}
Header: Authorization: Bearer <token>
```

### Bookings
```bash
# Create
POST /bookings
Header: Authorization: Bearer <token>
Body: {vehicleId, startDate, endDate, pickupLocation, dropoffLocation}

# List my bookings
GET /bookings
Header: Authorization: Bearer <token>

# Get booking details
GET /bookings/{id}
Header: Authorization: Bearer <token>

# Cancel
DELETE /bookings/{id}
Header: Authorization: Bearer <token>
```

### Payments
```bash
# Process payment
POST /payments
Header: Authorization: Bearer <token>
Body: {bookingId, amount, paymentMethod}

# Get invoice
GET /payments/invoice/{id}
Header: Authorization: Bearer <token>
```

### Admin
```bash
# Statistics
GET /admin/stats
Header: Authorization: Bearer <token>

# All bookings
GET /admin/bookings
Header: Authorization: Bearer <token>

# Reports
GET /admin/reports
Header: Authorization: Bearer <token>
```

---

## 💾 Database Quick Commands

```sql
-- Check users
SELECT id, email, role, created_at FROM users;

-- Check vehicles
SELECT id, name, daily_rate, status FROM vehicles;

-- Check bookings
SELECT b.id, u.email, v.name, b.status, b.start_date, b.end_date
FROM bookings b
JOIN users u ON u.id = b.user_id
JOIN vehicles v ON v.id = b.vehicle_id;

-- Check payments
SELECT id, booking_id, amount, status, payment_date FROM payments;

-- Check revenue
SELECT 
  SUM(amount) as total_revenue,
  COUNT(*) as total_payments,
  AVG(amount) as avg_payment
FROM payments WHERE status = 'COMPLETED';

-- User bookings
SELECT COUNT(*) FROM bookings WHERE user_id = 2;

-- Available vehicles
SELECT COUNT(*) FROM vehicles WHERE status = 'AVAILABLE';
```

---

## 🐛 Quick Troubleshooting

| Issue | Quick Fix |
|-------|-----------|
| Port 8080 in use | `lsof -i :8080` then `kill -9 <PID>` |
| Port 5173 in use | `lsof -i :5173` then `kill -9 <PID>` |
| MySQL not running | `brew services start mysql` (Mac) or `net start MySQL80` (Windows) |
| Dependencies not installed | `npm install` (frontend) or `mvn install` (backend) |
| API returns 401 | Clear localStorage, login again |
| Blank page | Check F12 console for errors, hard refresh page |
| Database tables missing | Restart backend (Hibernate auto-creates tables) |
| CORS error | Verify frontend .env has correct API URL |

---

## 📁 Key Files

```
Backend Config:
  src/main/resources/application.properties   - Server, database, JWT config
  src/main/resources/schema.sql              - Database schema

Frontend Config:
  frontend/.env                              - API base URL
  frontend/package.json                      - Dependencies & scripts
  frontend/vite.config.js                    - Vite configuration

Documentation:
  INSTALLATION_GUIDE.md                      - Detailed setup
  API_TESTING.md                             - Complete API docs
  TROUBLESHOOTING_CHECKLIST.md              - Problem solving
  COMPLETE_GUIDE.md                          - Full documentation
```

---

## ✅ Startup Checklist

- [ ] Java 17+ installed
- [ ] Maven 3.8+ installed
- [ ] MySQL running
- [ ] Node 16+ installed
- [ ] In project root directory
- [ ] Terminal 1: `mvn clean install && mvn spring-boot:run`
- [ ] Terminal 2: `cd frontend && npm install && npm run dev`
- [ ] Browser: Open http://localhost:5173
- [ ] Login with test credentials
- [ ] Browse vehicles and create booking

---

## 🔄 Sample Billing Calculation

**Booking Details:**
- Vehicle: Toyota Camry (₹50/day)
- Start Date: March 15, 2024
- End Date: March 20, 2024
- Duration: 5 days

**Calculation:**
- Subtotal: 5 days × ₹50/day = ₹250
- Tax (18% GST): ₹250 × 0.18 = ₹45
- **Total: ₹295**

---

## 📝 Git Commands (if using version control)

```bash
git add .                          # Stage all changes
git commit -m "message"            # Commit changes
git push origin main               # Push to repository
git pull origin main               # Pull latest changes
git status                         # Check status
git log --oneline                  # View commit history
```

---

## 🔧 Configuration Quick Links

### Change Backend Port
```properties
# In application.properties
server.port=8081
```

### Change Database Credentials
```properties
# In application.properties
spring.datasource.username=new_user
spring.datasource.password=new_password
```

### Change JWT Secret (Important!)
```properties
# In application.properties
jwt.secret=your_very_long_random_secret_key_here_min_256_chars
jwt.expiration=86400000  # 24 hours in milliseconds
```

### Change Frontend API URL
```
# In frontend/.env
VITE_API_BASE_URL=http://your-backend:8080/api
```

---

## 📊 Features at a Glance

| Feature | Frontend Route | Backend Endpoint | Notes |
|---------|---|---|---|
| Browse Vehicles | /vehicles | GET /vehicles | Public |
| Vehicle Details | /vehicle/:id | GET /vehicles/{id} | Public |
| Register | /register | POST /auth/register | Public |
| Login | /login | POST /auth/login | Public |
| Create Booking | /vehicle/:id → booking | POST /bookings | Auth required |
| My Bookings | /my-bookings | GET /bookings | Auth required |
| Invoice | /invoice/:id | GET /payments/invoice/:id | Auth required |
| Admin Dashboard | /admin/dashboard | GET /admin/stats | Admin only |
| Vehicle Management | /admin/vehicles | CRUD /vehicles | Admin only |

---

## 🎯 Testing Workflow

```
1. Start both servers
2. Open http://localhost:5173
3. Click "Login" or "Register"
4. Browse vehicles
5. Click "Book Now" on any vehicle
6. Select dates and location
7. Review and confirm booking
8. Process payment
9. View invoice
10. Go to "My Bookings" to see your bookings

Admin Testing:
1. Login as admin@vehiclerental.com
2. Click "Admin Dashboard"
3. View statistics
4. Click "Manage Vehicles"
5. Create/Edit/Delete vehicles
6. View all bookings
7. Generate reports
```

---

## 💡 Pro Tips

- **Clear Cookies**: F12 → Application → Clear All when issues occur
- **Check Network Tab**: F12 → Network to see API requests and responses
- **Use REST Client**: Install Postman or Thunder Client for API testing
- **Read Logs**: Backend terminal logs show errors and helpful info
- **Browser Console**: F12 → Console shows JavaScript errors
- **Enable Debug**: Set `logging.level.com.vehiclerental=DEBUG` in properties

---

## 📞 Support Resources

| Resource | Location |
|----------|----------|
| Setup Guide | INSTALLATION_GUIDE.md |
| API Documentation | API_TESTING.md |
| Troubleshooting | TROUBLESHOOTING_CHECKLIST.md |
| Full Guide | COMPLETE_GUIDE.md |
| Project Overview | README.md |
| Architecture | PROJECT_SUMMARY.md |

---

**Print this page and keep it handy while developing!**

**Version:** 1.0.0 | **Last Updated:** March 2024 | **Status:** Production Ready ✅
