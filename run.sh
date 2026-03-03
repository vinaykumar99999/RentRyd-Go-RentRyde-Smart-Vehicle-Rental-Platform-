#!/bin/bash

echo "================================================"
echo "  Vehicle Rental Management System"
echo "================================================"
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed"
    echo "Install with: brew install maven (Mac) or apt-get install maven (Linux)"
    exit 1
fi

# Check if Node.js is installed
if ! command -v node &> /dev/null; then
    echo "ERROR: Node.js is not installed"
    echo "Install from: https://nodejs.org/"
    exit 1
fi

echo "Checking MySQL..."
echo "Make sure MySQL is running on localhost:3306"
echo "Username: root, Password: root"
echo ""

# Create database
echo "Creating database..."
mysql -u root -e "CREATE DATABASE IF NOT EXISTS vehicle_rental_db;" 2>/dev/null

echo "Step 1: Building and starting Backend..."
echo "This will take about 1-2 minutes. Wait for 'Started VehicleRentalApplication'"
echo ""

# Start backend in background
mvn spring-boot:run &
BACKEND_PID=$!

echo ""
echo "Waiting 15 seconds for backend to start..."
sleep 15

echo ""
echo "Step 2: Installing frontend dependencies..."
cd frontend
npm install

echo ""
echo "Step 3: Starting frontend on http://localhost:5173/test"
echo "The page will test if backend is connected"
echo ""

npm run dev

# Kill backend when script exits
trap "kill $BACKEND_PID" EXIT
