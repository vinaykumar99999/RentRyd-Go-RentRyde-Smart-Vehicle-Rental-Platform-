import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../services/api';

const BookingPayment = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [booking, setBooking] = useState(null);
  const [loading, setLoading] = useState(true);
  const [paymentLoading, setPaymentLoading] = useState(false);
  const [paymentMethod, setPaymentMethod] = useState('CREDIT_CARD');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    fetchBooking();
  }, [id]);

  const fetchBooking = async () => {
    try {
      const response = await api.get(`/bookings/${id}`);
      if (response.data.success) {
        setBooking(response.data.data);
      }
    } catch (err) {
      setError('Failed to load booking');
    } finally {
      setLoading(false);
    }
  };

  const handlePayment = async (e) => {
    e.preventDefault();
    setPaymentLoading(true);
    setError('');

    try {
      const response = await api.post('/payments/process', null, {
        params: {
          bookingId: parseInt(id),
          paymentMethod,
        },
      });

      if (response.data.success) {
        setSuccess('Payment successful!');
        setTimeout(() => {
          navigate(`/invoice/${id}`);
        }, 2000);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Payment failed');
    } finally {
      setPaymentLoading(false);
    }
  };

  if (loading) {
    return <div className="text-center py-12">Loading booking...</div>;
  }

  if (!booking) {
    return <div className="text-center py-12">Booking not found</div>;
  }

  if (booking.status !== 'CONFIRMED') {
    return (
      <div className="max-w-4xl mx-auto px-4 py-12">
        <h1 className="text-4xl font-bold mb-8">Booking Payment</h1>
        <div className="card text-center py-12">
          {booking.status === 'PENDING' ? (
            <>
              <div className="text-6xl mb-4">⏳</div>
              <h2 className="text-2xl font-bold mb-4">Awaiting Admin Approval</h2>
              <p className="text-gray-600 mb-4">
                Your booking request is pending approval from the administrator.
                You will be notified once your booking is approved.
              </p>
            </>
          ) : booking.status === 'CANCELLED' ? (
            <>
              <div className="text-6xl mb-4">❌</div>
              <h2 className="text-2xl font-bold mb-4">Booking Declined</h2>
              <p className="text-gray-600 mb-4">
                Your booking request has been declined by the administrator.
              </p>
            </>
          ) : (
            <>
              <div className="text-6xl mb-4">ℹ️</div>
              <h2 className="text-2xl font-bold mb-4">Booking Status: {booking.status}</h2>
            </>
          )}
          <button
            onClick={() => navigate('/my-bookings')}
            className="btn-primary mt-4"
          >
            Back to My Bookings
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto px-4 py-12">
      <h1 className="text-4xl font-bold mb-8">Complete Your Booking</h1>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
        {/* Booking Summary */}
        <div className="card">
          <h2 className="text-2xl font-bold mb-6">Booking Summary</h2>

          <div className="space-y-4 mb-6 border-b pb-6">
            <div className="flex justify-between">
              <span>Vehicle</span>
              <span className="font-semibold">{booking.vehicleName}</span>
            </div>
            <div className="flex justify-between">
              <span>Check-in</span>
              <span className="font-semibold">{booking.startDate}</span>
            </div>
            <div className="flex justify-between">
              <span>Check-out</span>
              <span className="font-semibold">{booking.endDate}</span>
            </div>
            <div className="flex justify-between">
              <span>Days</span>
              <span className="font-semibold">{booking.numberOfDays} days</span>
            </div>
            <div className="flex justify-between">
              <span>Daily Rate</span>
              <span className="font-semibold">₹{booking.dailyRate}</span>
            </div>
          </div>

          <div className="space-y-2">
            <div className="flex justify-between">
              <span>Subtotal</span>
              <span>₹{booking.subtotal}</span>
            </div>
            <div className="flex justify-between text-blue-600">
              <span>Tax (18%)</span>
              <span>₹{booking.taxAmount}</span>
            </div>
            <div className="flex justify-between text-2xl font-bold border-t pt-2 mt-2">
              <span>Total</span>
              <span className="text-blue-600">₹{booking.totalAmount}</span>
            </div>
          </div>
        </div>

        {/* Payment Form */}
        <div className="card">
          <h2 className="text-2xl font-bold mb-6">Payment Details</h2>

          {error && (
            <div className="mb-4 p-4 bg-red-100 text-red-700 rounded-lg">
              {error}
            </div>
          )}

          {success && (
            <div className="mb-4 p-4 bg-green-100 text-green-700 rounded-lg">
              {success}
            </div>
          )}

          <form onSubmit={handlePayment} className="space-y-4">
            <div>
              <label className="block text-gray-700 font-medium mb-2">Payment Method</label>
              <select
                value={paymentMethod}
                onChange={(e) => setPaymentMethod(e.target.value)}
                className="input-field"
              >
                <option value="CREDIT_CARD">Credit Card</option>
                <option value="DEBIT_CARD">Debit Card</option>
                <option value="NET_BANKING">Net Banking</option>
                <option value="UPI">UPI</option>
                <option value="WALLET">Wallet</option>
              </select>
            </div>

            {paymentMethod === 'CREDIT_CARD' && (
              <>
                <div>
                  <label className="block text-gray-700 font-medium mb-2">Card Number</label>
                  <input
                    type="text"
                    placeholder="1234 5678 9012 3456"
                    className="input-field"
                    pattern="\d{16}"
                    required
                  />
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <label className="block text-gray-700 font-medium mb-2">Expiry</label>
                    <input
                      type="text"
                      placeholder="MM/YY"
                      className="input-field"
                      pattern="\d{2}/\d{2}"
                      required
                    />
                  </div>
                  <div>
                    <label className="block text-gray-700 font-medium mb-2">CVV</label>
                    <input
                      type="password"
                      placeholder="123"
                      className="input-field"
                      pattern="\d{3}"
                      required
                    />
                  </div>
                </div>
              </>
            )}

            <button
              type="submit"
              disabled={paymentLoading}
              className="btn-primary w-full disabled:opacity-50 text-lg py-3"
            >
              {paymentLoading ? 'Processing...' : `Pay ₹${booking.totalAmount}`}
            </button>
          </form>

          <p className="text-xs text-gray-600 mt-4 text-center">
            This is a demo. Use any card for testing.
          </p>
        </div>
      </div>
    </div>
  );
};

export default BookingPayment;
