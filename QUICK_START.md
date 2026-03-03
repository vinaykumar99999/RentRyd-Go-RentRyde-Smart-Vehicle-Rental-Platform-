# Vehicle Rental System - Quick Start Guide

Get the application running in 5 minutes!

## Prerequisites

- Java 17+
- MySQL 8.0+
- Node.js 16+
- Maven 3.6+

## Installation Steps

### Step 1: Database (2 minutes)

```bash
# Open MySQL
mysql -u root -p

# Run schema
CREATE DATABASE vehicle_rental_db;
USE vehicle_rental_db;
source /path/to/src/main/resources/schema.sql;

# Exit
exit
```

### Step 2: Backend (1 minute)

```bash
# Edit database credentials
# File: src/main/resources/application.properties
# Update: 
#   spring.datasource.password=your_mysql_password
#   jwt.secret=your_secret_key

# Run backend
mvn clean install
mvn spring-boot:run

# Success: "Tomcat started on port(s): 8080"
```

### Step 3: Frontend (2 minutes)

```bash
# In new terminal
cd frontend

# Install
npm install

# Run
npm run dev

# Success: "VITE v5.0.0 ready in ??? ms"
```

### Step 4: Access Application

1. Open: http://localhost:3000
2. Click "Register" or "Login"
3. Start using the application!

## Test Credentials

```
Email: test@example.com
Password: password123
```

Create your own account during registration!

## Key URLs

| Purpose | URL |
|---------|-----|
| Frontend Home | http://localhost:3000 |
| API Base | http://localhost:8080/api |
| Vehicles API | http://localhost:8080/api/vehicles |
| Bookings API | http://localhost:8080/api/bookings |

## Main Features

- **Browse Vehicles**: See available cars with pricing
- **Make Booking**: Select dates and book a vehicle
- **Process Payment**: Complete payment with multiple methods
- **View Invoice**: Print booking invoice
- **Admin Dashboard**: Manage vehicles and view stats

## Project Files

```
Backend:
├── VehicleRentalApplication.java     (Main app)
├── controller/                        (REST API)
├── service/                          (Business logic)
├── model/                            (Database entities)
└── schema.sql                        (Database)

Frontend:
├── App.jsx                           (Main app)
├── pages/                            (All pages)
├── components/                       (Reusable components)
└── services/                         (API & Auth)
```

## API Examples

### Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

### Get Vehicles
```bash
curl http://localhost:8080/api/vehicles \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Create Booking
```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "userId": 1,
    "vehicleId": 1,
    "startDate": "2024-03-10",
    "endDate": "2024-03-12",
    "pickupLocation": "Main Office",
    "dropoffLocation": "Main Office"
  }'
```

## Common Issues & Fixes

| Issue | Solution |
|-------|----------|
| Port 8080 already in use | Kill process: `lsof -i :8080` then `kill -9 PID` |
| MySQL connection failed | Check password in application.properties |
| Frontend can't connect API | Ensure backend is running on 8080 |
| "Unknown database" error | Run schema.sql from Step 1 |
| npm install fails | Delete node_modules and run again |

## File Locations

```
application.properties:     src/main/resources/
schema.sql:                src/main/resources/
Frontend config:           frontend/vite.config.js
React pages:               frontend/src/pages/
API client:                frontend/src/services/api.js
```

## Database Tables

1. **users** - User accounts
2. **vehicles** - Vehicle inventory
3. **bookings** - Rental bookings
4. **payments** - Payment records
5. **audit_logs** - Activity logs

## User Roles

- **CUSTOMER** - Regular user (default)
- **ADMIN** - Can manage vehicles and view reports

To create admin:
```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your@email.com';
```

## Billing Formula

```
Daily Rate × Number of Days = Subtotal
Subtotal × 18% = Tax (GST)
Subtotal + Tax = Total Amount
```

## Next Steps

1. **Customize**: Update colors in `tailwind.config.js`
2. **Add Features**: Extend services with new functionality
3. **Deploy**: Host on AWS, Azure, or Heroku
4. **Scale**: Add caching, optimize database

## Support

- **Full Setup**: See SETUP_GUIDE.md
- **Documentation**: See README.md
- **Project Info**: See PROJECT_SUMMARY.md

## What's Included

✅ Complete backend API
✅ React frontend app
✅ MySQL database
✅ User authentication
✅ Booking system
✅ Payment processing
✅ Admin dashboard
✅ Responsive design
✅ Full documentation

## Quick Tips

- Clear browser cache if styles don't update: Ctrl+Shift+Delete
- Backend logs show in console for debugging
- Frontend hot-reloads automatically on save
- JWT tokens expire after 24 hours
- Sample vehicles included in database

## Environment Files

**Backend config**:
```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/vehicle_rental_db
spring.datasource.username=root
spring.datasource.password=password
jwt.secret=your_secret_here
jwt.expiration=86400000
```

**Frontend proxy** (vite.config.js):
```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080/api',
    changeOrigin: true,
    rewrite: (path) => path.replace(/^\/api/, '')
  }
}
```

## Done! 🎉

Your Vehicle Rental System is now running. Go to http://localhost:3000 and start using it!

For detailed documentation, see README.md and SETUP_GUIDE.md.
