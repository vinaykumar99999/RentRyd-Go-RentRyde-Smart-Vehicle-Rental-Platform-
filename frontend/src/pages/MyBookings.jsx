import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { authService } from '../services/auth';

const MyBookings = () => {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const user = authService.getUser();

  useEffect(() => {
    fetchBookings();
  }, []);

  const fetchBookings = async () => {
    try {
      setLoading(true);
      const response = await api.get('/bookings');
      if (response.data.success) {
        setBookings(response.data.data);
      }
    } catch (err) {
      setError('Failed to load bookings');
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = async (bookingId) => {
    if (!window.confirm('Are you sure you want to cancel this booking?')) {
      return;
    }

    try {
      const response = await api.delete(`/bookings/${bookingId}`);
      if (response.data.success) {
        setBookings(bookings.map(b => 
          b.id === bookingId ? { ...b, status: 'CANCELLED' } : b
        ));
      }
    } catch (err) {
      alert('Failed to cancel booking');
    }
  };

  if (loading) {
    return <div className="text-center py-12">Loading bookings...</div>;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 py-12">
      <h1 className="text-4xl font-bold mb-8">My Bookings</h1>

      {error && (
        <div className="mb-4 p-4 bg-red-100 text-red-700 rounded-lg">
          {error}
        </div>
      )}

      {bookings.length === 0 ? (
        <div className="card text-center">
          <p className="text-gray-600 mb-4">You don't have any bookings yet.</p>
          <Link to="/vehicles" className="btn-primary">
            Browse Vehicles
          </Link>
        </div>
      ) : (
        <div className="space-y-4">
          {bookings.map(booking => (
            <div key={booking.id} className="card">
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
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
                    {booking.status === 'CONFIRMED' && (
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
                    <button
                      onClick={() => handleCancel(booking.id)}
                      className="btn-danger"
                    >
                      Cancel Booking
                    </button>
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
