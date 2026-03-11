import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import authService from '../services/auth';

const Navbar = () => {
  const [isOpen, setIsOpen] = useState(false);
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [isAuthenticated, setIsAuthenticated] = useState(false);

  // Update auth state when component mounts or when navigating
  useEffect(() => {
    const updateAuth = () => {
      setUser(authService.getUser());
      setIsAuthenticated(authService.isAuthenticated());
    };
    
    // Check on mount and when the component becomes visible
    updateAuth();
  }, []);

  const handleLogout = () => {
    authService.logout();
    // Force a full page reload to reset all state
    window.location.href = '/home';
  };

  return (
    <nav className="bg-blue-600 text-white shadow-lg">
      <div className="max-w-7xl mx-auto px-4 py-4">
        <div className="flex justify-between items-center">
          <Link to="/" className="text-2xl font-bold">
            VehicleRental
          </Link>

          <div className="hidden md:flex gap-6 items-center">
            <Link to="/" className="hover:text-blue-200">Home</Link>
            <Link to="/vehicles" className="hover:text-blue-200">Vehicles</Link>
            
            {isAuthenticated && (
              <>
                {(user?.role === 'ADMIN' || user?.role === 'SUPER_ADMIN') && (
                  <Link to="/admin/dashboard" className="hover:text-blue-200">Admin</Link>
                )}
                {/* Only show My Bookings for customers */}
                {user?.role === 'CUSTOMER' && (
                  <Link to="/my-bookings" className="hover:text-blue-200">My Bookings</Link>
                )}
                <Link to="/notifications" className="hover:text-blue-200">Notifications</Link>
                <span className="text-blue-200">{user?.email}</span>
                <button
                  onClick={handleLogout}
                  className="bg-red-600 px-4 py-2 rounded hover:bg-red-700"
                >
                  Logout
                </button>
              </>
            )}
            
            {!isAuthenticated && (
              <>
                <Link to="/admin-login" className="hover:text-blue-200">Admin</Link>
                <Link to="/login" className="hover:text-blue-200">Login</Link>
                <Link to="/register" className="bg-green-600 px-4 py-2 rounded hover:bg-green-700">
                  Register
                </Link>
              </>
            )}
          </div>

          <button
            className="md:hidden text-white"
            onClick={() => setIsOpen(!isOpen)}
          >
            ☰
          </button>
        </div>

        {isOpen && (
          <div className="md:hidden mt-4 flex flex-col gap-4">
            <Link to="/" className="hover:text-blue-200">Home</Link>
            <Link to="/vehicles" className="hover:text-blue-200">Vehicles</Link>
            
            {isAuthenticated && (
              <>
                {(user?.role === 'ADMIN' || user?.role === 'SUPER_ADMIN') && (
                  <Link to="/admin/dashboard" className="hover:text-blue-200">Admin</Link>
                )}
                {/* Only show My Bookings for customers */}
                {user?.role === 'CUSTOMER' && (
                  <Link to="/my-bookings" className="hover:text-blue-200">My Bookings</Link>
                )}
                <Link to="/notifications" className="hover:text-blue-200">Notifications</Link>
                <button
                  onClick={handleLogout}
                  className="bg-red-600 px-4 py-2 rounded hover:bg-red-700 text-left"
                >
                  Logout
                </button>
              </>
            )}
            
            {!isAuthenticated && (
              <>
                <Link to="/admin-login" className="hover:text-blue-200">Admin</Link>
                <Link to="/login" className="hover:text-blue-200">Login</Link>
                <Link to="/register" className="bg-green-600 px-4 py-2 rounded hover:bg-green-700">
                  Register
                </Link>
              </>
            )}
          </div>
        )}
      </div>
    </nav>
  );
};

export default Navbar;
