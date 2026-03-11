import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import authService from '../services/auth';
import { notificationApi } from '../services/api';

const Navbar = () => {
  const [isOpen, setIsOpen] = useState(false);
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);

  // Update auth state when component mounts or when navigating
  useEffect(() => {
    const updateAuth = () => {
      setUser(authService.getUser());
      setIsAuthenticated(authService.isAuthenticated());
    };
    
    // Check on mount and when the component becomes visible
    updateAuth();
  }, []);

  // Fetch unread notification count
  useEffect(() => {
    const fetchUnreadCount = async () => {
      if (isAuthenticated && user) {
        try {
          console.log('[DEBUG] Fetching unread notification count...');
          const response = await notificationApi.getUnreadCount();
          console.log('[DEBUG] Full response:', response);
          console.log('[DEBUG] Response data:', response.data);
          
          // Handle different response structures
          let count = 0;
          if (response.data && response.data.data && typeof response.data.data.count === 'number') {
            count = response.data.data.count;
          } else if (response.data && typeof response.data.count === 'number') {
            count = response.data.count;
          }
          
          console.log('[DEBUG] Unread count:', count);
          setUnreadCount(count);
        } catch (error) {
          console.error('[DEBUG] Error fetching unread count:', error);
        }
      }
    };

    fetchUnreadCount();

    // Poll for new notifications every 10 seconds
    const interval = setInterval(fetchUnreadCount, 10000);
    
    // Listen for storage events (e.g., when notifications are read)
    const handleStorageChange = (e) => {
      if (e.key === 'notificationsRead') {
        fetchUnreadCount();
        localStorage.removeItem('notificationsRead');
      }
    };
    
    // Also refresh when user focuses on the window (comes back to tab)
    const handleFocus = () => {
      fetchUnreadCount();
    };
    
    window.addEventListener('storage', handleStorageChange);
    window.addEventListener('focus', handleFocus);
    
    return () => {
      clearInterval(interval);
      window.removeEventListener('storage', handleStorageChange);
      window.removeEventListener('focus', handleFocus);
    };
  }, [isAuthenticated, user]);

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
                <Link to="/notifications" className="relative hover:text-blue-200">
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
                  </svg>
                  {unreadCount > 0 && (
                    <span className="absolute -top-2 -right-2 bg-red-500 text-white text-xs font-bold rounded-full h-5 w-5 flex items-center justify-center">
                      {unreadCount > 99 ? '99+' : unreadCount}
                    </span>
                  )}
                </Link>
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
                <Link to="/notifications" className="relative hover:text-blue-200 flex items-center">
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
                  </svg>
                  {unreadCount > 0 && (
                    <span className="absolute -top-2 -right-2 bg-red-500 text-white text-xs font-bold rounded-full h-5 w-5 flex items-center justify-center ml-1">
                      {unreadCount > 99 ? '99+' : unreadCount}
                    </span>
                  )}
                  <span className="ml-1">Notifications</span>
                </Link>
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
