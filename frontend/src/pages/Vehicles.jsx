import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import authService from '../services/auth';
import { notificationApi } from '../services/api';

const Vehicles = () => {
  const [vehicles, setVehicles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [filter, setFilter] = useState('');
  const [sortBy, setSortBy] = useState('dailyRate');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [showAvailableOnly, setShowAvailableOnly] = useState(false);
  
  // Admin request modal states
  const [showRequestModal, setShowRequestModal] = useState(false);
  const [requestMessage, setRequestMessage] = useState('');
  const [requestLoading, setRequestLoading] = useState(false);
  const [requestError, setRequestError] = useState('');
  const [requestSuccess, setRequestSuccess] = useState(false);
  
  // Get user info
  const user = authService.getUser();
  const isCustomer = user?.role === 'CUSTOMER';

  useEffect(() => {
    fetchVehicles();
  }, []);

  const fetchVehicles = async () => {
    try {
      setLoading(true);
      let url = '/vehicles';
      
      // If dates are selected and show available only is checked, fetch available vehicles
      if (showAvailableOnly && startDate && endDate) {
        url = `/vehicles/available?startDate=${startDate}&endDate=${endDate}`;
      }
      
      const response = await api.get(url);
      if (response.data.success) {
        setVehicles(response.data.data);
      }
    } catch (err) {
      setError('Failed to load vehicles');
    } finally {
      setLoading(false);
    }
  };

  const handleSearchByDate = () => {
    setShowAvailableOnly(true);
    fetchVehicles();
  };

  const handleClearFilters = () => {
    setStartDate('');
    setEndDate('');
    setShowAvailableOnly(false);
    fetchVehicles();
  };

  const handleRequestAdmin = async (e) => {
    e.preventDefault();
    setRequestLoading(true);
    setRequestError('');
    setRequestSuccess(false);
    
    try {
      console.log('Sending admin request with message:', requestMessage);
      const response = await notificationApi.requestAdminRole(requestMessage);
      console.log('Admin request response:', response);
      if (response.data && response.data.success) {
        setRequestSuccess(true);
        setRequestMessage('');
        setTimeout(() => {
          setShowRequestModal(false);
          setRequestSuccess(false);
        }, 2000);
      } else {
        setRequestError(response.data?.message || 'Failed to send request');
      }
    } catch (err) {
      console.error('Admin request error:', err);
      const errorMsg = err.response?.data?.message || err.response?.data?.error || err.message || 'Failed to send admin request';
      setRequestError(errorMsg);
    } finally {
      setRequestLoading(false);
    }
  };

  const filteredVehicles = filter
    ? vehicles.filter(v => v.vehicleType.toLowerCase() === filter.toLowerCase())
    : vehicles;

  const sortedVehicles = [...filteredVehicles].sort((a, b) => {
    if (sortBy === 'dailyRate') return a.dailyRate - b.dailyRate;
    if (sortBy === 'name') return a.name.localeCompare(b.name);
    return 0;
  });

  const vehicleIcons = {
    'Sedan': '🚗',
    'SUV': '🚙',
    'Hatchback': '🚐',
    'default': '🚘'
  };

  const vehicleCategories = [
    { value: '', label: 'All Types', icon: '🚗' },
    { value: 'Sedan', label: 'Sedan', icon: '🚗' },
    { value: 'SUV', label: 'SUV', icon: '🚙' },
    { value: 'Hatchback', label: 'Hatchback', icon: '🚐' }
  ];

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-slate-50 to-blue-50 py-12">
        <div className="max-w-7xl mx-auto px-4">
          <div className="animate-pulse">
            <div className="h-10 bg-gray-200 rounded w-64 mb-8"></div>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
              {[1, 2, 3, 4, 5, 6].map(i => (
                <div key={i} className="bg-white rounded-2xl h-96"></div>
              ))}
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-blue-50 to-indigo-50">
      {/* Header */}
      <div className="bg-gradient-to-r from-blue-600 to-indigo-600 py-16">
        <div className="max-w-7xl mx-auto px-4">
          <div className="flex justify-between items-start">
            <div>
              <h1 className="text-4xl md:text-5xl font-bold text-white mb-4">
                Our Fleet
              </h1>
              <p className="text-blue-100 text-xl max-w-2xl">
                Choose from our wide selection of well-maintained vehicles for your perfect journey
              </p>
            </div>
            {/* Admin Request Button - Only for Customers */}
            {isCustomer && (
              <button
                onClick={() => setShowRequestModal(true)}
                className="bg-purple-600 hover:bg-purple-700 text-white px-4 py-2 rounded-lg font-medium shadow-lg transition-colors"
              >
                Request Admin
              </button>
            )}
          </div>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 py-12">
        {error && (
          <div className="mb-8 p-4 bg-red-100 border border-red-400 text-red-700 rounded-xl">
            {error}
          </div>
        )}

        {/* Filters & Sort */}
        <div className="bg-white rounded-2xl shadow-md p-6 mb-10">
          {/* Date Search Section */}
          <div className="mb-6 pb-6 border-b border-gray-100">
            <h3 className="text-lg font-semibold text-gray-800 mb-4">Check Availability</h3>
            <div className="flex flex-wrap gap-4 items-end">
              <div>
                <label className="block text-sm font-medium text-gray-600 mb-2">Start Date</label>
                <input
                  type="date"
                  value={startDate}
                  onChange={(e) => setStartDate(e.target.value)}
                  className="px-4 py-2.5 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-200"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600 mb-2">End Date</label>
                <input
                  type="date"
                  value={endDate}
                  onChange={(e) => setEndDate(e.target.value)}
                  className="px-4 py-2.5 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-200"
                />
              </div>
              <button
                onClick={handleSearchByDate}
                disabled={!startDate || !endDate}
                className="px-6 py-2.5 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl font-medium disabled:opacity-50 disabled:cursor-not-allowed hover:shadow-lg transition-all"
              >
                Check Availability
              </button>
              {(startDate || endDate) && (
                <button
                  onClick={handleClearFilters}
                  className="px-6 py-2.5 bg-gray-100 text-gray-700 rounded-xl font-medium hover:bg-gray-200 transition-all"
                >
                  Clear
                </button>
              )}
            </div>
            {showAvailableOnly && (
              <p className="mt-3 text-sm text-green-600 font-medium">
                ✓ Showing available vehicles for selected dates
              </p>
            )}
          </div>

          <div className="flex flex-col md:flex-row gap-6 justify-between items-center">
            {/* Category Filter */}
            <div className="flex flex-wrap gap-3">
              {vehicleCategories.map(cat => (
                <button
                  key={cat.value}
                  onClick={() => setFilter(cat.value)}
                  className={`px-5 py-2.5 rounded-xl font-medium transition-all duration-300 ${
                    filter === cat.value
                      ? 'bg-blue-600 text-white shadow-lg shadow-blue-200'
                      : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                  }`}
                >
                  <span className="mr-2">{cat.icon}</span>
                  {cat.label}
                </button>
              ))}
            </div>

            {/* Sort */}
            <div className="flex items-center gap-3">
              <label className="text-gray-600 font-medium">Sort by:</label>
              <select
                value={sortBy}
                onChange={(e) => setSortBy(e.target.value)}
                className="px-4 py-2.5 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-200 bg-white"
              >
                <option value="dailyRate">Price: Low to High</option>
                <option value="name">Name</option>
              </select>
            </div>
          </div>
          
          <div className="mt-4 text-gray-500">
            Showing {sortedVehicles.length} vehicles
          </div>
        </div>

        {sortedVehicles.length === 0 ? (
          <div className="text-center py-20">
            <div className="text-6xl mb-4">🔍</div>
            <h3 className="text-2xl font-bold text-gray-700 mb-2">No vehicles found</h3>
            <p className="text-gray-500">Try adjusting your filters</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
            {sortedVehicles.map(vehicle => (
              <Link
                key={vehicle.id}
                to={`/vehicle/${vehicle.id}`}
                className="group bg-white rounded-2xl overflow-hidden shadow-md hover:shadow-2xl transition-all duration-300 hover:-translate-y-2"
              >
                {/* Vehicle Image - show provider image or fallback to icon */}
                <div className={`relative h-56 flex items-center justify-center overflow-hidden ${
                  vehicle.status === 'AVAILABLE' 
                    ? 'bg-gradient-to-br from-blue-50 to-indigo-50' 
                    : 'bg-gradient-to-br from-gray-100 to-gray-200'
                }`}>
                  {vehicle.imageUrl ? (
                    <img 
                      src={vehicle.imageUrl} 
                      alt={vehicle.name}
                      className="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500"
                      onError={(e) => {
                        e.target.style.display = 'none';
                        e.target.nextSibling.style.display = 'flex';
                      }}
                    />
                  ) : null}
                  <span className={`text-8xl group-hover:scale-110 transition-transform duration-500 ${vehicle.imageUrl ? 'hidden' : 'flex'} items-center justify-center absolute inset-0`}>
                    {vehicleIcons[vehicle.vehicleType] || vehicleIcons.default}
                  </span>
                  
                  {/* Status Badge */}
                  <div className={`absolute top-4 right-4 px-3 py-1.5 rounded-full text-sm font-semibold shadow-md ${
                    vehicle.status === 'AVAILABLE' 
                      ? 'bg-green-500 text-white' 
                      : 'bg-red-500 text-white'
                  }`}>
                    {vehicle.status === 'AVAILABLE' ? '✓ Available' : '✗ Unavailable'}
                  </div>

                  {/* Vehicle Type Badge */}
                  <div className="absolute top-4 left-4 px-3 py-1.5 bg-white/90 backdrop-blur-sm rounded-full text-sm font-medium text-gray-700 shadow-md">
                    {vehicle.vehicleType}
                  </div>
                </div>

                {/* Vehicle Details */}
                <div className="p-6">
                  <h3 className="text-xl font-bold text-gray-800 mb-2 group-hover:text-blue-600 transition-colors">
                    {vehicle.name}
                  </h3>
                  <p className="text-gray-500 mb-5">{vehicle.model}</p>
                  
                  {/* Specifications */}
                  <div className="grid grid-cols-2 gap-4 mb-6">
                    <div className="flex items-center gap-2 text-gray-600">
                      <div className="w-8 h-8 bg-blue-50 rounded-lg flex items-center justify-center">
                        <svg className="w-4 h-4 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
                        </svg>
                      </div>
                      <span className="text-sm">{vehicle.transmission}</span>
                    </div>
                    <div className="flex items-center gap-2 text-gray-600">
                      <div className="w-8 h-8 bg-green-50 rounded-lg flex items-center justify-center">
                        <svg className="w-4 h-4 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19.428 15.428a2 2 0 00-1.022-.547l-2.387-.477a6 6 0 00-3.86.517l-.318.158a6 6 0 01-3.86.517L6.05 15.21a2 2 0 00-1.806.547M8 4h8l-1 1v5.172a2 2 0 00.586 1.414l5 5c1.26 1.26.367 3.414-1.415 3.414H4.828c-1.782 0-2.674-2.154-1.414-3.414l5-5A2 2 0 009 10.172V5L8 4z" />
                        </svg>
                      </div>
                      <span className="text-sm">{vehicle.fuelType}</span>
                    </div>
                    <div className="flex items-center gap-2 text-gray-600">
                      <div className="w-8 h-8 bg-purple-50 rounded-lg flex items-center justify-center">
                        <svg className="w-4 h-4 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
                        </svg>
                      </div>
                      <span className="text-sm">{vehicle.capacity} Seats</span>
                    </div>
                    <div className="flex items-center gap-2 text-gray-600">
                      <div className="w-8 h-8 bg-orange-50 rounded-lg flex items-center justify-center">
                        <svg className="w-4 h-4 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
                        </svg>
                      </div>
                      <span className="text-sm">{vehicle.mileage} km/l</span>
                    </div>
                  </div>

                  {/* Price & Action */}
                  <div className="flex justify-between items-center pt-5 border-t border-gray-100">
                    <div>
                      <span className="text-3xl font-bold text-blue-600">₹{vehicle.dailyRate}</span>
                      <span className="text-gray-400 text-sm">/day</span>
                    </div>
                    <button className="px-6 py-2.5 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl font-semibold shadow-lg shadow-blue-200 group-hover:shadow-xl transition-all duration-300 group-hover:scale-105">
                      View Details
                    </button>
                  </div>
                </div>
              </Link>
            ))}
          </div>
        )}
      </div>

      {/* Admin Request Modal */}
      {showRequestModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md mx-4 text-gray-800">
            <h2 className="text-xl font-bold mb-4">Request Admin Access</h2>
            <p className="text-gray-600 mb-4">
              Submit a request to become an administrator. The superadmin will review your request and respond.
            </p>
            
            {requestSuccess ? (
              <div className="bg-green-100 border border-green-400 text-green-700 px-4 py-3 rounded mb-4">
                Request submitted successfully! The superadmin will review your request.
              </div>
            ) : (
              <form onSubmit={handleRequestAdmin}>
                <div className="mb-4">
                  <label className="block text-sm font-medium mb-2">
                    Reason for request (optional)
                  </label>
                  <textarea
                    value={requestMessage}
                    onChange={(e) => setRequestMessage(e.target.value)}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    rows="3"
                    placeholder="Explain why you need admin access..."
                  />
                </div>
                
                {requestError && (
                  <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
                    {requestError}
                  </div>
                )}
                
                <div className="flex gap-3 justify-end">
                  <button
                    type="button"
                    onClick={() => {
                      setShowRequestModal(false);
                      setRequestMessage('');
                      setRequestError('');
                    }}
                    className="px-4 py-2 border border-gray-300 rounded hover:bg-gray-100"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    disabled={requestLoading}
                    className="px-4 py-2 bg-purple-600 text-white rounded hover:bg-purple-700 disabled:opacity-50"
                  >
                    {requestLoading ? 'Sending...' : 'Submit Request'}
                  </button>
                </div>
              </form>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default Vehicles;
