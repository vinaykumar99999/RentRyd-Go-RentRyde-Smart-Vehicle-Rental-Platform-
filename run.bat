@echo off
title Vehicle Rental System - Startup
color 0A

echo.
echo ================================================
echo  Vehicle Rental Management System
echo ================================================
echo.
echo Starting application...
echo.

REM Check if Maven is installed
mvn --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven from: https://maven.apache.org/download.cgi
    echo And add it to your system PATH
    pause
    exit /b 1
)

REM Check if Node.js is installed
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Node.js is not installed or not in PATH
    echo Please install Node.js from: https://nodejs.org/
    pause
    exit /b 1
)

echo Checking MySQL...
echo Make sure MySQL is running on localhost:3306
echo Username: root, Password: root (or update application.properties)
echo.

echo Step 1: Building and starting Backend...
echo This will take a minute. The message "Started VehicleRentalApplication" 
echo means it's ready. Do not close this window!
echo.
start "Backend" cmd /k "mvn spring-boot:run"

echo Waiting 10 seconds before starting frontend...
timeout /t 10 /nobreak

cd frontend

echo Step 2: Installing frontend dependencies...
call npm install

echo Step 3: Starting frontend...
echo The frontend will open at http://localhost:5173
echo If it doesn't open automatically, please visit http://localhost:5173/test
start "" http://localhost:5173/test
call npm run dev

pause
