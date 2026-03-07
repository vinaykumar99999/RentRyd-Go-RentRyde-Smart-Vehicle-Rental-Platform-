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
  const [showTerms, setShowTerms] = useState(false);
  const [agreedToTerms, setAgreedToTerms] = useState(false);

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

    if (!startDate || !endDate) {
      setError('Please select start and end dates');
      return;
    }

    // Show terms dialog first
    setShowTerms(true);
  };

  const handleConfirmBooking = async () => {
    if (!agreedToTerms) {
      setError('Please agree to the terms and conditions to proceed.');
      return;
    }

    setShowTerms(false);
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

      {/* Terms and Conditions Modal */}
      {showTerms && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-lg max-w-2xl w-full max-h-[80vh] overflow-y-auto">
            <div className="p-6">
              <h2 className="text-2xl font-bold mb-4">Terms and Conditions</h2>
              <div className="prose max-w-none text-sm text-gray-600 mb-6">
                <h3 className="font-semibold text-gray-800 mb-2">1. Rental Agreement</h3>
                <p className="mb-4">By booking this vehicle, you agree to enter into a rental agreement with VRMS. The rental period begins on the start date and ends on the end date specified in your booking.</p>

                <h3 className="font-semibold text-gray-800 mb-2">2. Insurance Coverage</h3>
                <p className="mb-4">Comprehensive insurance coverage is mandatory for all rentals. The cost of insurance is included in your rental price. Coverage includes:</p>
                <ul className="list-disc pl-5 mb-4">
                  <li>Collision Damage Waiver (CDW)</li>
                  <li>Third Party Liability Insurance</li>
                  <li>Personal Accident Insurance</li>
                  <li>Theft Protection</li>
                </ul>

                <h3 className="font-semibold text-gray-800 mb-2">3. Driver Requirements</h3>
                <p className="mb-4">All drivers must be at least 21 years of age and possess a valid driver's license. Additional driver fees may apply for additional drivers.</p>

                <h3 className="font-semibold text-gray-800 mb-2">4. Vehicle Condition</h3>
                <p className="mb-4">The vehicle must be returned in the same condition as when rented. Any damage beyond normal wear and tear will be charged to the renter.</p>

                <h3 className="font-semibold text-gray-800 mb-2">5. Cancellation Policy</h3>
                <p className="mb-4">Free cancellation is available up to 24 hours before the pickup time. After that, a one-day rental fee may be charged.</p>

                <h3 className="font-semibold text-gray-800 mb-2">6. Fuel Policy</h3>
                <p className="mb-4">The vehicle will be provided with a full tank of fuel and should be returned with a full tank. A refueling charge will apply if the tank is not full.</p>

                <h3 className="font-semibold text-gray-800 mb-2">7. Late Returns</h3>
                <p className="mb-4">Late returns will be charged at an hourly rate. Returns more than 2 hours late will be charged for an additional day.</p>

                <h3 className="font-semibold text-gray-800 mb-2">8. Liability</h3>
                <p className="mb-4">The renter is responsible for any damages to third parties or their property during the rental period, up to the coverage limits specified in the insurance policy.</p>
              </div>

              <div className="flex items-center gap-2 mb-4">
                <input
                  type="checkbox"
                  id="agreeTermsModal"
                  checked={agreedToTerms}
                  onChange={(e) => setAgreedToTerms(e.target.checked)}
                  className="w-4 h-4 text-blue-600"
                />
                <label htmlFor="agreeTermsModal" className="text-sm text-gray-700">
                  I have read and agree to the terms and conditions
                </label>
              </div>

              <div className="flex gap-4">
                <button
                  onClick={() => {
                    setShowTerms(false);
                    setAgreedToTerms(false);
                  }}
                  className="flex-1 px-4 py-2 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-50 transition-colors"
                >
                  Cancel
                </button>
                <button
                  onClick={handleConfirmBooking}
                  disabled={!agreedToTerms || bookingLoading}
                  className="flex-1 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50 transition-colors"
                >
                  {bookingLoading ? 'Processing...' : 'Confirm Booking'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default VehicleDetail;
