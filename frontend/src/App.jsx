import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Navbar from './components/Navbar';
import Footer from './components/Footer';
import ProtectedRoute from './components/ProtectedRoute';
import authService from './services/auth';

// Pages
import Landing from './pages/Landing';
import Home from './pages/Home';
import Login from './pages/Login';
import AdminLogin from './pages/AdminLogin';
import Register from './pages/Register';
import Vehicles from './pages/Vehicles';
import VehicleDetail from './pages/VehicleDetail';
import MyBookings from './pages/MyBookings';
import BookingPayment from './pages/BookingPayment';
import Invoice from './pages/Invoice';
import AdminDashboard from './pages/AdminDashboard';
import AdminVehicles from './pages/AdminVehicles';
import Notifications from './pages/Notifications';
import Test from './pages/Test';

function App() {
  // Get user's role from auth service
  const getUserRole = () => {
    const user = authService.getUser();
    return user?.role || null;
  };

  const [currentUserRole, setCurrentUserRole] = useState(() => getUserRole());

  // Update role when user logs in/out
  useEffect(() => {
    const handleStorageChange = () => {
      setCurrentUserRole(getUserRole());
    };
    
    window.addEventListener('storage', handleStorageChange);
    window.addEventListener('authChange', handleStorageChange);
    
    // Check on mount
    setCurrentUserRole(getUserRole());
    
    return () => {
      window.removeEventListener('storage', handleStorageChange);
      window.removeEventListener('authChange', handleStorageChange);
    };
  }, []);

  return (
    <Router>
      <div className="flex flex-col min-h-screen">
        <Navbar />
        
        <main className="flex-grow">
          <Routes>
            {/* Public Routes */}
            <Route path="/" element={<Home />} />
            <Route path="/home" element={<Home />} />
            <Route path="/test" element={<Test />} />
            <Route path="/login" element={<Login />} />
            <Route path="/admin-login" element={<AdminLogin />} />
            <Route path="/register" element={<Register />} />
            <Route path="/vehicles" element={<Vehicles />} />
            <Route path="/vehicle/:id" element={<VehicleDetail />} />

            {/* Protected Customer Routes - Only for CUSTOMER role (not for ADMIN/SUPER_ADMIN) */}
            <Route
              path="/my-bookings"
              element={
                <ProtectedRoute requiredRole="CUSTOMER">
                  <MyBookings />
                </ProtectedRoute>
              }
            />
            <Route
              path="/booking/:id"
              element={
                <ProtectedRoute>
                  <BookingPayment />
                </ProtectedRoute>
              }
            />
            <Route
              path="/invoice/:id"
              element={
                <ProtectedRoute>
                  <Invoice />
                </ProtectedRoute>
              }
            />

            {/* Protected Admin/Provider Routes */}
            <Route
              path="/admin/dashboard"
              element={
                <ProtectedRoute requiredRole={['ADMIN', 'SUPER_ADMIN']}>
                  <AdminDashboard />
                </ProtectedRoute>
              }
            />
            <Route
              path="/admin/vehicles"
              element={
                <ProtectedRoute requiredRole={['ADMIN', 'SUPER_ADMIN']}>
                  <AdminVehicles />
                </ProtectedRoute>
              }
            />

            {/* Protected Routes - All authenticated users */}
            <Route
              path="/notifications"
              element={
                <ProtectedRoute>
                  <Notifications />
                </ProtectedRoute>
              }
            />

            {/* Default redirect based on role */}
            <Route path="/dashboard" element={
              currentUserRole === 'SUPER_ADMIN' || currentUserRole === 'ADMIN' ? <Navigate to="/admin/dashboard" /> : <Navigate to="/my-bookings" />
            } />

            {/* 404 Route */}
            <Route path="*" element={<div className="text-center py-12">Page not found</div>} />
          </Routes>
        </main>

        <Footer />
      </div>
    </Router>
  );
}

export default App;
