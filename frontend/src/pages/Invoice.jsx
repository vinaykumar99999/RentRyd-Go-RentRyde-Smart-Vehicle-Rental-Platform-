import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../services/api';

const Invoice = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [booking, setBooking] = useState(null);
  const [payment, setPayment] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchInvoiceData();
  }, [id]);

  const fetchInvoiceData = async () => {
    try {
      const bookingResponse = await api.get(`/bookings/${id}`);
      if (bookingResponse.data.success) {
        setBooking(bookingResponse.data.data);
      }

      const paymentResponse = await api.get(`/payments/booking/${id}`);
      if (paymentResponse.data.success) {
        setPayment(paymentResponse.data.data);
      }
    } catch (err) {
      setError('Failed to load invoice');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="text-center py-12">Loading invoice...</div>;
  }

  if (!booking) {
    return <div className="text-center py-12">Invoice not found</div>;
  }

  const invoiceDate = new Date().toLocaleDateString();

  return (
    <div className="max-w-4xl mx-auto px-4 py-12">
      <button
        onClick={() => navigate('/my-bookings')}
        className="mb-6 text-blue-600 hover:text-blue-800 font-medium"
      >
        ← Back to My Bookings
      </button>

      <div className="card bg-white">
        {/* Header */}
        <div className="mb-8 pb-8 border-b">
          <h1 className="text-4xl font-bold text-blue-600 mb-2">INVOICE</h1>
          <p className="text-gray-600">Invoice #: BK-{booking.id}</p>
          <p className="text-gray-600">Date: {invoiceDate}</p>
        </div>

        <div className="grid grid-cols-2 gap-8 mb-8">
          {/* Company Info */}
          <div>
            <h3 className="font-bold mb-2">VehicleRental System</h3>
            <p className="text-gray-600">123 Main Street</p>
            <p className="text-gray-600">City, Country</p>
            <p className="text-gray-600">info@vehiclerental.com</p>
            <p className="text-gray-600">+1-800-123-4567</p>
          </div>

          {/* Billing To */}
          <div>
            <h3 className="font-bold mb-2">Bill To:</h3>
            <p className="text-gray-600">Booking ID: {booking.id}</p>
            <p className="text-gray-600">Status: {booking.status}</p>
            {payment && (
              <>
                <p className="text-gray-600">Payment ID: {payment.id}</p>
                <p className="text-gray-600">Transaction: {payment.transactionId}</p>
              </>
            )}
          </div>
        </div>

        {/* Booking Details */}
        <table className="w-full mb-8">
          <thead>
            <tr className="border-b-2 border-gray-300">
              <th className="text-left py-2">Description</th>
              <th className="text-right py-2">Details</th>
            </tr>
          </thead>
          <tbody>
            <tr className="border-b border-gray-200">
              <td className="py-2">Vehicle</td>
              <td className="text-right">{booking.vehicleName}</td>
            </tr>
            <tr className="border-b border-gray-200">
              <td className="py-2">Rental Period</td>
              <td className="text-right">{booking.startDate} to {booking.endDate}</td>
            </tr>
            <tr className="border-b border-gray-200">
              <td className="py-2">Number of Days</td>
              <td className="text-right">{booking.numberOfDays} days</td>
            </tr>
            <tr className="border-b border-gray-200">
              <td className="py-2">Daily Rate</td>
              <td className="text-right">₹{booking.dailyRate}</td>
            </tr>
            <tr className="border-b border-gray-200">
              <td className="py-2">Pickup Location</td>
              <td className="text-right">{booking.pickupLocation}</td>
            </tr>
            <tr className="border-b border-gray-200">
              <td className="py-2">Dropoff Location</td>
              <td className="text-right">{booking.dropoffLocation}</td>
            </tr>
          </tbody>
        </table>

        {/* Summary */}
        <div className="flex justify-end mb-8">
          <div className="w-full md:w-1/3">
            <div className="border-t-2 border-gray-300 pt-4">
              <div className="flex justify-between mb-2">
                <span>Subtotal:</span>
                <span>₹{booking.subtotal}</span>
              </div>
              <div className="flex justify-between mb-4 text-blue-600">
                <span>Tax (18%):</span>
                <span>₹{booking.taxAmount}</span>
              </div>
              <div className="flex justify-between text-xl font-bold border-t-2 border-gray-300 pt-4 text-blue-600">
                <span>Total Amount:</span>
                <span>₹{booking.totalAmount}</span>
              </div>
            </div>
          </div>
        </div>

        {/* Payment Info */}
        {payment && (
          <div className="bg-green-50 border border-green-200 p-4 rounded mb-8">
            <h3 className="font-bold mb-2 text-green-800">Payment Status: {payment.status}</h3>
            <p className="text-green-700 text-sm">
              Payment Method: {payment.paymentMethod}
            </p>
            {payment.paymentDate && (
              <p className="text-green-700 text-sm">
                Payment Date: {new Date(payment.paymentDate).toLocaleDateString()}
              </p>
            )}
          </div>
        )}

        {/* Footer */}
        <div className="text-center text-gray-600 text-sm pt-8 border-t">
          <p>Thank you for choosing VehicleRental System!</p>
          <p className="mt-2">For questions or support, contact: support@vehiclerental.com</p>
        </div>
      </div>

      {/* Print Button */}
      <div className="mt-6 flex gap-4 justify-center">
        <button
          onClick={() => window.print()}
          className="btn-primary"
        >
          Print Invoice
        </button>
        <button
          onClick={() => navigate('/my-bookings')}
          className="btn-secondary"
        >
          Back to Bookings
        </button>
      </div>
    </div>
  );
};

export default Invoice;
