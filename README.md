# Vehicle Rental Management System

A full-stack web application for managing vehicle rentals with user authentication, booking management, payment processing, and admin dashboard.

## Tech Stack

### Backend
- **Framework**: Java Spring Boot 3.1.5
- **Database**: MySQL 8.0
- **Security**: JWT Token Authentication with BCrypt
- **API**: RESTful API with Spring Web, Spring Data JPA, Spring Security
- **Build Tool**: Maven

### Frontend
- **Framework**: React 18.2
- **Build Tool**: Vite
- **Styling**: Tailwind CSS
- **HTTP Client**: Axios
- **Routing**: React Router v6

## Project Structure

```
project/
├── src/main/
│   ├── java/com/vehiclerental/
│   │   ├── controller/       # REST Controllers
│   │   ├── service/          # Business Logic
│   │   ├── repository/       # Data Access
│   │   ├── model/            # JPA Entities
│   │   ├── dto/              # Data Transfer Objects
│   │   ├── security/         # JWT & Security Config
│   │   └── config/           # Spring Configuration
│   └── resources/
│       ├── application.properties
│       └── schema.sql        # Database Schema
├── frontend/
│   ├── src/
│   │   ├── pages/            # React Pages
│   │   ├── components/       # Reusable Components
│   │   ├── services/         # API & Auth Services
│   │   ├── App.jsx
│   │   └── main.jsx
│   └── vite.config.js
└── pom.xml                   # Maven Configuration
```

## Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Node.js 16+ and npm/pnpm
- Maven 3.6+

## Installation & Setup

### 1. Database Setup

```bash
# Create database
mysql -u root -p
CREATE DATABASE vehicle_rental_db;

# Run schema (from MySQL client)
source src/main/resources/schema.sql;
```

### 2. Backend Setup

```bash
# Update database credentials in application.properties
# src/main/resources/application.properties
# Change: spring.datasource.username=your_username
#         spring.datasource.password=your_password
#         jwt.secret=your_very_long_secret_key_change_this

# Build backend
mvn clean install

# Run backend
mvn spring-boot:run
# Backend will run on http://localhost:8080
```

### 3. Frontend Setup

```bash
cd frontend

# Install dependencies
npm install
# or
pnpm install

# Update API base URL if needed
# src/services/api.js - Ensure API_BASE_URL matches backend

# Run development server
npm run dev
# or
pnpm dev

# Frontend will run on http://localhost:3000
```

## Database Schema

### Tables

1. **users** - User accounts with roles (CUSTOMER, ADMIN)
2. **vehicles** - Vehicle inventory with daily rates and status
3. **bookings** - Rental bookings with dates and pricing
4. **payments** - Payment records for completed bookings
5. **audit_logs** - Activity logging for audit trail

### Key Features

- User registration and login with email validation
- JWT-based authentication and authorization
- Role-based access control (Customer vs Admin)
- Vehicle inventory management
- Booking system with date availability checking
- Automatic billing calculation with 18% GST tax
- Payment processing and invoice generation
- Admin dashboard with statistics and reporting

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `GET /api/auth/verify` - Verify token

### Vehicles
- `GET /api/vehicles` - Get all vehicles
- `GET /api/vehicles/{id}` - Get vehicle details
- `GET /api/vehicles/available` - Get available vehicles (date range)
- `POST /api/vehicles` - Add vehicle (Admin)
- `PUT /api/vehicles/{id}` - Update vehicle (Admin)
- `DELETE /api/vehicles/{id}` - Delete vehicle (Admin)

### Bookings
- `POST /api/bookings` - Create booking
- `GET /api/bookings` - Get user bookings
- `GET /api/bookings/{id}` - Get booking details
- `PUT /api/bookings/{id}/status` - Update booking status
- `DELETE /api/bookings/{id}` - Cancel booking

### Payments
- `POST /api/payments/process` - Process payment
- `GET /api/payments/booking/{bookingId}` - Get payment details

### Admin
- `GET /api/admin/stats` - Dashboard statistics
- `GET /api/admin/bookings` - All bookings
- `GET /api/admin/reports` - Reports and analytics

## Features

### Customer Features
- Browse available vehicles
- Filter by vehicle type
- View vehicle details
- Make bookings with date selection
- View booking history
- Manage bookings (cancel, view status)
- Complete payment via multiple methods
- Generate and print invoices

### Admin Features
- Dashboard with key statistics
- Vehicle inventory management (add/edit/delete)
- View all bookings across system
- Generate reports and analytics
- Monitor revenue
- User management insights

## Authentication & Security

- **Password Hashing**: BCrypt with strength 10
- **Token Storage**: JWT tokens stored in localStorage
- **Token Expiration**: 24 hours
- **CORS**: Configured for frontend origin
- **Authorization**: Role-based access control
- **SQL Injection Prevention**: JPA parameterized queries

## Billing Calculation

```
Daily Rate × Number of Days = Subtotal
Subtotal × 18% = Tax Amount
Subtotal + Tax Amount = Total Amount
```

## Error Handling

All API responses follow consistent format:

**Success**:
```json
{
  "success": true,
  "message": "Operation successful",
  "data": {...}
}
```

**Error**:
```json
{
  "success": false,
  "message": "Error message",
  "error": "Detailed error"
}
```

## Testing Credentials

After running the schema, test with:
```
Email: test@example.com
Password: password123
Role: CUSTOMER
```

## Configuration Files

### Backend (application.properties)
```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/vehicle_rental_db
spring.datasource.username=root
spring.datasource.password=root
jwt.secret=your_secret_key_here
jwt.expiration=86400000
```

### Frontend (vite.config.js)
```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080/api',
      changeOrigin: true
    }
  }
}
```

## Development Tips

1. **Frontend** - Changes auto-reload with Hot Module Replacement (HMR)
2. **Backend** - Restart with `mvn spring-boot:run` after code changes
3. **Database** - Check schema initialization in application.properties
4. **CORS** - Ensure frontend origin is whitelisted in SecurityConfig
5. **JWT** - Token is automatically added to requests via Axios interceptor

## Deployment

### Production Checklist
1. Update JWT secret to a strong random value
2. Update database credentials and use secured connection
3. Build frontend: `npm run build`
4. Package backend: `mvn clean package`
5. Configure CORS for production origin
6. Enable HTTPS
7. Setup database backups
8. Configure environment variables

## Troubleshooting

**Backend fails to start**
- Check MySQL is running
- Verify database credentials in application.properties
- Check port 8080 is available
- Review logs for detailed errors

**Frontend can't connect to API**
- Verify backend is running on http://localhost:8080
- Check CORS configuration in SecurityConfig
- Ensure API base URL in api.js matches backend

**Authentication issues**
- Clear localStorage and try again
- Verify JWT secret in application.properties
- Check token expiration settings

## License

This project is provided as-is for educational purposes.

## Support

For issues or questions, refer to the code comments and Spring Boot/React documentation.
