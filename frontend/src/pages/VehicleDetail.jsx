import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../services/api';
import { authService } from '../services/auth';

const VehicleDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [vehicle, setVehicle] = useState(null);
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [loading, setLoading] = useState(true);
  const [bookingLoading, setBookingLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const user = authService.getUser();

  useEffect(() => {
    fetchVehicle();
  }, [id]);

  const fetchVehicle = async () => {
    try {
      const response = await api.get(`/vehicles/${id}`);
      if (response.data.success) {
        setVehicle(response.data.data);
      }
    } catch (err) {
      setError('Failed to load vehicle');
    } finally {
      setLoading(false);
    }
  };

  const handleBooking = async (e) => {
    e.preventDefault();
    if (!user) {
      navigate('/login');
      return;
    }

    setBookingLoading(true);
    setError('');
    setSuccess('');

    try {
      const response = await api.post('/bookings', {
        userId: user.id,
        vehicleId: parseInt(id),
        startDate,
        endDate,
        pickupLocation: 'Main Office',
        dropoffLocation: 'Main Office',
      });

      if (response.data.success) {
        setSuccess('Booking created! Redirecting to payment...');
        setTimeout(() => {
          navigate(`/booking/${response.data.data.id}`);
        }, 2000);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create booking');
    } finally {
      setBookingLoading(false);
    }
  };

  if (loading) {
    return <div className="text-center py-12">Loading vehicle...</div>;
  }

  if (!vehicle) {
    return <div className="text-center py-12">Vehicle not found</div>;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 py-12">
      <button
        onClick={() => navigate('/vehicles')}
        className="mb-6 text-blue-600 hover:text-blue-800 font-medium"
      >
        ← Back to Vehicles
      </button>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
        {/* Vehicle Image and Details */}
        <div>
          <div className="card">
            {vehicle.imageUrl ? (
              <img
                src={vehicle.imageUrl}
                alt={vehicle.name}
                className="w-full h-80 object-cover rounded mb-4"
              />
            ) : (
              <div className="w-full h-80 bg-gray-300 rounded flex items-center justify-center text-6xl mb-4">
                🚗
              </div>
            )}
            <h1 className="text-3xl font-bold mb-2">{vehicle.name}</h1>
            <p className="text-xl text-gray-600 mb-4">{vehicle.model} • {vehicle.vehicleType}</p>

            <div className="grid grid-cols-2 gap-4 mb-6">
              <div>
                <p className="text-gray-600 text-sm">Fuel Type</p>
                <p className="font-semibold">{vehicle.fuelType}</p>
              </div>
              <div>
                <p className="text-gray-600 text-sm">Transmission</p>
                <p className="font-semibold">{vehicle.transmission}</p>
              </div>
              <div>
                <p className="text-gray-600 text-sm">Capacity</p>
                <p className="font-semibold">{vehicle.capacity} seats</p>
              </div>
              <div>
                <p className="text-gray-600 text-sm">Mileage</p>
                <p className="font-semibold">{vehicle.mileage} km</p>
              </div>
            </div>

            <div className="flex justify-between items-center p-4 bg-blue-50 rounded">
              <span className="text-2xl font-bold text-blue-600">
                ₹{vehicle.dailyRate}/day
              </span>
              <span className={`px-4 py-2 rounded text-white font-medium ${
                vehicle.status === 'AVAILABLE' ? 'bg-green-600' : 'bg-red-600'
              }`}>
                {vehicle.status}
              </span>
            </div>
          </div>
        </div>

        {/* Booking Form */}
        <div className="card">
          <h2 className="text-2xl font-bold mb-6">Book This Vehicle</h2>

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

          <form onSubmit={handleBooking} className="space-y-4">
            <div>
              <label className="block text-gray-700 font-medium mb-2">Start Date</label>
              <input
                type="date"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                required
                className="input-field"
              />
            </div>

            <div>
              <label className="block text-gray-700 font-medium mb-2">End Date</label>
              <input
                type="date"
                value={endDate}
                onChange={(e) => setEndDate(e.target.value)}
                required
                className="input-field"
              />
            </div>

            <div>
              <label className="block text-gray-700 font-medium mb-2">Pickup Location</label>
              <input
                type="text"
                defaultValue="Main Office"
                className="input-field"
                disabled
              />
            </div>

            <div>
              <label className="block text-gray-700 font-medium mb-2">Dropoff Location</label>
              <input
                type="text"
                defaultValue="Main Office"
                className="input-field"
                disabled
              />
            </div>

            <button
              type="submit"
              disabled={bookingLoading || vehicle.status !== 'AVAILABLE'}
              className="btn-primary w-full disabled:opacity-50"
            >
              {bookingLoading ? 'Creating Booking...' : 'Book Now'}
            </button>
          </form>

          <p className="text-sm text-gray-600 mt-4">
            By booking, you agree to our terms and conditions. Include comprehensive insurance coverage.
          </p>
        </div>
      </div>
    </div>
  );
};

export default VehicleDetail;
