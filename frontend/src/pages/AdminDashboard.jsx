import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';

const AdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      const response = await api.get('/admin/stats');
      if (response.data.success) {
        setStats(response.data.data);
      }
    } catch (err) {
      setError('Failed to load dashboard stats');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="text-center py-12">Loading dashboard...</div>;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 py-12">
      <h1 className="text-4xl font-bold mb-8">Admin Dashboard</h1>

      {error && (
        <div className="mb-4 p-4 bg-red-100 text-red-700 rounded-lg">
          {error}
        </div>
      )}

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div className="card bg-blue-50">
          <p className="text-gray-600 text-sm mb-2">Total Users</p>
          <p className="text-3xl font-bold text-blue-600">{stats?.totalUsers || 0}</p>
        </div>

        <div className="card bg-green-50">
          <p className="text-gray-600 text-sm mb-2">Total Vehicles</p>
          <p className="text-3xl font-bold text-green-600">{stats?.totalVehicles || 0}</p>
        </div>

        <div className="card bg-purple-50">
          <p className="text-gray-600 text-sm mb-2">Total Bookings</p>
          <p className="text-3xl font-bold text-purple-600">{stats?.totalBookings || 0}</p>
        </div>

        <div className="card bg-orange-50">
          <p className="text-gray-600 text-sm mb-2">Total Revenue</p>
          <p className="text-3xl font-bold text-orange-600">₹{stats?.totalRevenue || 0}</p>
        </div>
      </div>

      {/* More Stats */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
        <div className="card">
          <h3 className="text-xl font-bold mb-4">Booking Status</h3>
          <div className="space-y-2">
            <div className="flex justify-between">
              <span>Pending</span>
              <span className="font-bold">{stats?.pendingBookings || 0}</span>
            </div>
            <div className="flex justify-between">
              <span>Completed</span>
              <span className="font-bold">{stats?.completedBookings || 0}</span>
            </div>
          </div>
        </div>

        <div className="card">
          <h3 className="text-xl font-bold mb-4">Quick Actions</h3>
          <div className="space-y-2">
            <Link to="/admin/vehicles" className="block btn-primary text-center">
              Manage Vehicles
            </Link>
            <Link to="/admin/bookings" className="block btn-secondary text-center">
              View All Bookings
            </Link>
            <Link to="/admin/reports" className="block text-center px-4 py-2 bg-amber-600 text-white rounded hover:bg-amber-700 font-medium">
              View Reports
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
