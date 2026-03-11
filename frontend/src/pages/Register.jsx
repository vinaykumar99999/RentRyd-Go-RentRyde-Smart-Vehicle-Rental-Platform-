import React, { useState, useEffect } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { authService } from '../services/auth';

const Register = () => {
  const location = useLocation();
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    phone: '',
    address: '',
    role: 'CUSTOMER' // Default to CUSTOMER
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  
  useEffect(() => {
    if (authService.isAuthenticated()) {
      window.location.href = '/home';
    }
  }, [location]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await authService.register(
        formData.email,
        formData.password,
        formData.firstName,
        formData.lastName,
        formData.phone,
        formData.address,
        formData.role
      );
      const { data } = response;
      
      if (data.success) {
        authService.setAuthData(data.token, data);
        
        // If vehicle owner selected, show a message about pending approval
        if (formData.role === 'VEHICLE_OWNER') {
          alert('Your account has been created! Your request to become a Vehicle Owner has been submitted and is pending approval. You will be notified once a Super Admin reviews your request.');
        }
        window.location.href = '/home';
      } else {
        setError(data.message || 'Registration failed');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-600 via-indigo-600 to-purple-700 flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <div className="inline-flex items-center justify-center w-20 h-20 bg-white/20 backdrop-blur-sm rounded-2xl mb-4">
            <span className="text-4xl">🚗</span>
          </div>
          <h1 className="text-3xl font-bold text-white">Create Account</h1>
          <p className="text-blue-200 mt-2">Join VehicleRental today</p>
        </div>

        <div className="bg-white rounded-3xl shadow-2xl p-8">
          {error && (
            <div className="mb-6 p-4 bg-red-50 border border-red-200 text-red-600 rounded-xl flex items-center gap-2">
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <p className="text-gray-600 text-sm">Select your account type</p>
            </div>

            <div className="grid grid-cols-2 gap-4">
              <label className={`cursor-pointer border-2 rounded-xl p-4 transition-all ${
                formData.role === 'CUSTOMER' 
                  ? 'border-blue-500 bg-blue-50' 
                  : 'border-gray-200 hover:border-gray-300'
              }`}>
                <input
                  type="radio"
                  name="role"
                  value="CUSTOMER"
                  checked={formData.role === 'CUSTOMER'}
                  onChange={handleChange}
                  className="hidden"
                />
                <div className="text-center">
                  <div className="text-2xl mb-1">👤</div>
                  <p className="font-semibold text-gray-800">Customer</p>
                  <p className="text-xs text-gray-500 mt-1">Browse & rent vehicles</p>
                </div>
              </label>
              
              <label className={`cursor-pointer border-2 rounded-xl p-4 transition-all ${
                formData.role === 'VEHICLE_OWNER' 
                  ? 'border-blue-500 bg-blue-50' 
                  : 'border-gray-200 hover:border-gray-300'
              }`}>
                <input
                  type="radio"
                  name="role"
                  value="VEHICLE_OWNER"
                  checked={formData.role === 'VEHICLE_OWNER'}
                  onChange={handleChange}
                  className="hidden"
                />
                <div className="text-center">
                  <div className="text-2xl mb-1">🚗</div>
                  <p className="font-semibold text-gray-800">Vehicle Owner</p>
                  <p className="text-xs text-gray-500 mt-1">List & manage vehicles</p>
                </div>
              </label>
            </div>

            {formData.role === 'VEHICLE_OWNER' && (
              <div className="p-3 bg-amber-50 border border-amber-200 rounded-xl">
                <p className="text-amber-700 text-sm">
                  📋 Your request to become a Vehicle Owner will be sent to the Super Admin for approval. 
                  You'll be able to list vehicles after your request is approved.
                </p>
              </div>
            )}

            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-gray-700 font-semibold mb-2">First Name</label>
                <input type="text" name="firstName" value={formData.firstName} onChange={handleChange} required
                  className="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="First name" />
              </div>
              <div>
                <label className="block text-gray-700 font-semibold mb-2">Last Name</label>
                <input type="text" name="lastName" value={formData.lastName} onChange={handleChange} required
                  className="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="Last name" />
              </div>
            </div>

            <div>
              <label className="block text-gray-700 font-semibold mb-2">Email</label>
              <input type="email" name="email" value={formData.email} onChange={handleChange} required
                className="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="Enter your email" />
            </div>

            <div>
              <label className="block text-gray-700 font-semibold mb-2">Password</label>
              <input type="password" name="password" value={formData.password} onChange={handleChange} required minLength={6}
                className="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="At least 6 characters" />
            </div>

            <div>
              <label className="block text-gray-700 font-semibold mb-2">Phone</label>
              <input type="tel" name="phone" value={formData.phone} onChange={handleChange}
                className="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="Phone number" />
            </div>

            <div>
              <label className="block text-gray-700 font-semibold mb-2">Address</label>
              <input type="text" name="address" value={formData.address} onChange={handleChange}
                className="w-full px-4 py-3 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="Your address" />
            </div>

            <button type="submit" disabled={loading}
              className="w-full py-4 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl font-bold text-lg shadow-lg hover:shadow-xl transition-all disabled:opacity-50">
              {loading ? 'Creating account...' : 'Create Account'}
            </button>
          </form>

          <div className="mt-6 text-center">
            <p className="text-gray-600">
              Already have an account? <Link to="/login" className="text-blue-600 font-semibold hover:text-blue-700">Login here</Link>
            </p>
          </div>
        </div>

        <div className="text-center mt-6">
          <Link to="/" className="text-blue-200 hover:text-white">← Back to Home</Link>
        </div>
      </div>
    </div>
  );
};

export default Register;
