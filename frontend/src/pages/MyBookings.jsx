import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { authService } from '../services/auth';

const MyBookings = () => {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cancellingId, setCancellingId] = useState(null);
  
  // Get user from auth service
  const user = authService.getUser();
  const userRole = user?.role || 'CUSTOMER';
  
  // Determine page title based on role
  const getPageTitle = () => {
    switch (userRole) {
      case 'ADMIN':
      case 'ADMIN_VEHICLE_OWNER':
        return 'Vehicle Bookings';
      case 'SUPER_ADMIN':
        return 'All Bookings';
      default:
        return 'My Bookings';
    }
  };

  const getPageDescription = () => {
    switch (userRole) {
      case 'ADMIN':
      case 'ADMIN_VEHICLE_OWNER':
        return 'Bookings for your vehicles';
      case 'SUPER_ADMIN':
        return 'All bookings on the platform';
      default:
        return 'Your booking history';
    }
  };

  useEffect(() => {
    fetchBookings();
  }, []);

  const fetchBookings = async () => {
    try {
      setLoading(true);
      
      // Debug: Check if token exists
      const token = localStorage.getItem('authToken');
      const tokenExists = !!token;
      console.log('[MyBookings] Token exists:', tokenExists);
      console.log('[MyBookings] Token value:', token ? token.substring(0, 20) + '...' : 'none');
      
      if (!tokenExists) {
        alert('No auth token found! Please login again.');
        return;
      }
      
      // Get user role to determine which endpoint to call
      const currentUser = authService.getUser();
      console.log('[MyBookings] User role:', currentUser?.role);
      
      // Determine the correct endpoint based on user role
      let endpoint = '/bookings/my';
      if (currentUser?.role === 'ADMIN' || currentUser?.role === 'ADMIN_VEHICLE_OWNER') {
        // Admin should see bookings for their vehicles
        endpoint = '/bookings/admin/all';
      } else if (currentUser?.role === 'SUPER_ADMIN') {
        // Super Admin should see all bookings
        endpoint = '/bookings/all';
      }
      
      console.log('[MyBookings] Fetching from endpoint:', endpoint);
      const response = await api.get(endpoint);
      console.log('Bookings response:', response.data);
      if (response.data.success) {
        setBookings(response.data.data);
      } else {
        // Check if user not found error - need to re-login
        if (response.data.message === 'Unauthorized' || response.data.message?.includes('User not found')) {
          alert('Your session has expired. Please login again.');
          localStorage.removeItem('authToken');
          localStorage.removeItem('user');
          window.location.href = '/login';
          return;
        }
        setError(response.data.message || 'Failed to load bookings');
      }
    } catch (err) {
      console.error('Error fetching bookings:', err);
      console.error('Error response:', err.response);
      
      // Check if user not found or unauthorized - need to re-login
      if (err.response?.status === 401 || err.response?.data?.message?.includes('User not found')) {
        alert('Your session has expired. Please login again.');
        localStorage.removeItem('authToken');
        localStorage.removeItem('user');
        window.location.href = '/login';
        return;
      }
      
      const errorMsg = err.response?.data?.message || 'Failed to load bookings. Please try again.';
      alert('Error: ' + errorMsg);
      setError(errorMsg);
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = async (bookingId) => {
    if (!window.confirm('Are you sure you want to cancel this booking?')) {
      return;
    }

    setCancellingId(bookingId);
    try {
      const response = await api.delete(`/bookings/${bookingId}`);
      if (response.data.success) {
        setBookings(bookings.map(b => 
          b.id === bookingId ? { ...b, status: 'CANCELLED' } : b
        ));
        alert('Booking cancelled successfully');
      } else {
        alert(response.data.message || 'Failed to cancel booking');
      }
    } catch (err) {
      console.error('Cancel booking error:', err);
      const errorMsg = err.response?.data?.message || 'Failed to cancel booking. Please try again.';
      alert('Error: ' + errorMsg);
    } finally {
      setCancellingId(null);
    }
  };

  if (loading) {
    return <div className="text-center py-12">Loading bookings...</div>;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 py-12">
      <h1 className="text-4xl font-bold mb-2">{getPageTitle()}</h1>
      <p className="text-gray-600 mb-8">{getPageDescription()}</p>

      {error && (
        <div className="mb-4 p-4 bg-red-100 text-red-700 rounded-lg">
          {error}
        </div>
      )}

      {bookings.length === 0 ? (
        <div className="card text-center">
          <p className="text-gray-600 mb-4">
            {userRole === 'CUSTOMER' ? "You don't have any bookings yet." : 
             userRole === 'ADMIN' || userRole === 'ADMIN_VEHICLE_OWNER' ? 
               "No bookings for your vehicles yet." : 
               "No bookings on the platform yet."}
          </p>
          {userRole === 'CUSTOMER' && (
            <Link to="/vehicles" className="btn-primary">
              Browse Vehicles
            </Link>
          )}
        </div>
      ) : (
        <div className="space-y-4">
          {bookings.map(booking => (
            <div key={booking.id} className="card">
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
                {/* Show customer name for admin/super admin */}
                {(userRole === 'ADMIN' || userRole === 'ADMIN_VEHICLE_OWNER' || userRole === 'SUPER_ADMIN') && (
                  <div>
                    <p className="text-gray-600 text-sm">Customer</p>
                    <p className="font-semibold">{booking.userName || `User #${booking.userId}`}</p>
                  </div>
                )}
                {/* Show owner admin name for Super Admin */}
                {userRole === 'SUPER_ADMIN' && (
                  <div>
                    <p className="text-gray-600 text-sm">Owner Admin</p>
                    <p className="font-semibold">{booking.ownerName || (booking.ownerId ? `Admin #${booking.ownerId}` : 'N/A')}</p>
                  </div>
                )}
                <div>
                  <p className="text-gray-600 text-sm">Vehicle</p>
                  <p className="font-semibold">{booking.vehicleName}</p>
                </div>
                <div>
                  <p className="text-gray-600 text-sm">Dates</p>
                  <p className="font-semibold">{booking.startDate} to {booking.endDate}</p>
                </div>
                <div>
                  <p className="text-gray-600 text-sm">Total Amount</p>
                  <p className="font-semibold text-lg">₹{booking.totalAmount}</p>
                </div>
                <div>
                  <p className="text-gray-600 text-sm">Status</p>
                  <span className={`px-3 py-1 rounded text-white text-sm font-medium ${
                    booking.status === 'COMPLETED' ? 'bg-green-600' :
                    booking.status === 'CANCELLED' ? 'bg-red-600' :
                    booking.status === 'CONFIRMED' ? 'bg-blue-600' :
                    'bg-yellow-600'
                  }`}>
                    {booking.status}
                  </span>
                </div>
              </div>

              <div className="mt-4 grid grid-cols-2 gap-2 text-sm text-gray-600">
                <p>Days: {booking.numberOfDays}</p>
                <p>Daily Rate: ₹{booking.dailyRate}</p>
                <p>Subtotal: ₹{booking.subtotal}</p>
                <p>Tax (18%): ₹{booking.taxAmount}</p>
              </div>

              <div className="mt-4 flex gap-4">
                {booking.status !== 'COMPLETED' && booking.status !== 'CANCELLED' && (
                  <>
                    {/* Super Admin cannot complete payment - only customers can */}
                    {booking.status === 'CONFIRMED' && userRole !== 'SUPER_ADMIN' && (
                      <Link
                        to={`/booking/${booking.id}`}
                        className="btn-primary"
                      >
                        Complete Payment
                      </Link>
                    )}
                    {booking.status === 'PENDING' && (
                      <div className="bg-yellow-50 border border-yellow-200 text-yellow-800 px-4 py-2 rounded">
                        ⏳ Waiting for admin approval
                      </div>
                    )}
                    {/* Super Admin cannot cancel bookings - they can only view */}
                    {userRole !== 'SUPER_ADMIN' && (
                      <button
                        onClick={() => handleCancel(booking.id)}
                        disabled={cancellingId === booking.id}
                        className={`btn-danger ${cancellingId === booking.id ? 'opacity-50 cursor-not-allowed' : ''}`}
                      >
                        {cancellingId === booking.id ? 'Cancelling...' : 'Cancel Booking'}
                      </button>
                    )}
                  </>
                )}
                <Link
                  to={`/invoice/${booking.id}`}
                  className="btn-secondary"
                >
                  View Invoice
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MyBookings;
