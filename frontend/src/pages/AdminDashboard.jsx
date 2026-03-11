import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api, { bookingApi, adminUserApi, adminBookingApi, adminPaymentApi } from '../services/api';
import authService from '../services/auth';

const AdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [pendingBookings, setPendingBookings] = useState([]);
  const [allBookings, setAllBookings] = useState([]);
  const [payments, setPayments] = useState([]);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [processing, setProcessing] = useState(null);
  const [showUserManagement, setShowUserManagement] = useState(false);
  const [showAllBookings, setShowAllBookings] = useState(false);
  const [showPayments, setShowPayments] = useState(false);
  const [userLoading, setUserLoading] = useState(false);
  const [editingUser, setEditingUser] = useState(null);
  const [editFormData, setEditFormData] = useState({ firstName: '', lastName: '', email: '', phone: '' });
  const [customerHistory, setCustomerHistory] = useState(null);
  const [viewingCustomerId, setViewingCustomerId] = useState(null);

  // Get current user's role
  const currentUser = authService.getUser();
  console.log('[AdminDashboard] Current user:', currentUser);
  const isSuperAdmin = currentUser?.role === 'SUPER_ADMIN';
  const isAdmin = currentUser?.role === 'ADMIN' || currentUser?.role === 'ADMIN_VEHICLE_OWNER';
  const canManageBookings = isAdmin && !isSuperAdmin; // Only admins (not super admin) can approve/reject

  console.log('[AdminDashboard] isSuperAdmin:', isSuperAdmin, 'isAdmin:', isAdmin, 'canManageBookings:', canManageBookings);

  useEffect(() => {
    fetchStats();
    fetchPendingBookings();
    if (isSuperAdmin) {
      fetchUsers();
    }
  }, []);

  const fetchStats = async () => {
    try {
      console.log('[AdminDashboard] Fetching stats from /admin/stats');
      const response = await api.get('/admin/stats');
      console.log('[AdminDashboard] Stats response:', response.data);
      if (response.data.success) {
        setStats(response.data.data);
      }
    } catch (err) {
      console.error('[AdminDashboard] Failed to fetch stats:', err);
      setError('Failed to load dashboard stats: ' + (err.response?.data?.message || err.message));
    } finally {
      setLoading(false);
    }
  };

  const fetchPendingBookings = async () => {
    try {
      console.log('[AdminDashboard] Fetching pending bookings from /bookings/pending');
      const response = await bookingApi.getPendingBookings();
      console.log('[AdminDashboard] Pending bookings response:', response.data);
      if (response.data.success) {
        setPendingBookings(response.data.data);
      }
    } catch (err) {
      console.error('[AdminDashboard] Failed to fetch pending bookings:', err);
    }
  };

  const fetchAllBookings = async () => {
    setProcessing('loading_bookings');
    try {
      console.log('[AdminDashboard] Fetching all bookings from /admin/bookings');
      const response = await adminBookingApi.getAllBookings();
      console.log('[AdminDashboard] All bookings response:', response.data);
      if (response.data.success) {
        setAllBookings(response.data.data);
      }
    } catch (err) {
      console.error('[AdminDashboard] Failed to fetch all bookings:', err);
      alert('Failed to fetch all bookings: ' + (err.response?.data?.message || err.message));
    } finally {
      setProcessing(null);
    }
  };

  const fetchPayments = async () => {
    setProcessing('loading_payments');
    try {
      console.log('[AdminDashboard] Fetching payments from /admin/payments');
      const response = await adminPaymentApi.getAllPayments();
      console.log('[AdminDashboard] Payments response:', response.data);
      if (response.data.success) {
        setPayments(response.data.data);
      }
    } catch (err) {
      console.error('[AdminDashboard] Failed to fetch payments:', err);
      alert('Failed to fetch payments: ' + (err.response?.data?.message || err.message));
    } finally {
      setProcessing(null);
    }
  };

  // User management functions (Super Admin only)
  const fetchUsers = async () => {
    setUserLoading(true);
    try {
      console.log('[AdminDashboard] Fetching users from /admin/users');
      const response = await adminUserApi.getAllUsers();
      console.log('[AdminDashboard] Users response:', response.data);
      if (response.data.success) {
        setUsers(response.data.data);
      }
    } catch (err) {
      console.error('[AdminDashboard] Failed to fetch users:', err);
      setError('Failed to load users: ' + (err.response?.data?.message || err.message));
    } finally {
      setUserLoading(false);
    }
  };

  const handleEditUser = (user) => {
    setEditingUser(user.id);
    setEditFormData({
      firstName: user.firstName || '',
      lastName: user.lastName || '',
      email: user.email || '',
      phone: user.phone || ''
    });
  };

  const handleSaveUser = async (userId) => {
    setProcessing(`save_${userId}`);
    try {
      const response = await adminUserApi.updateUser(userId, editFormData);
      if (response.data.success) {
        alert('User updated successfully!');
        setEditingUser(null);
        fetchUsers();
      }
    } catch (err) {
      alert('Failed to update user: ' + (err.response?.data?.message || err.message));
    } finally {
      setProcessing(null);
    }
  };

  const handleDeleteUser = async (userId) => {
    if (!confirm('Are you sure you want to delete this user? This action cannot be undone.')) return;
    setProcessing(`delete_${userId}`);
    try {
      const response = await adminUserApi.deleteUser(userId);
      if (response.data.success) {
        alert('User deleted successfully!');
        fetchUsers();
      }
    } catch (err) {
      alert('Failed to delete user: ' + (err.response?.data?.message || err.message));
    } finally {
      setProcessing(null);
    }
  };

  const handlePromoteToAdmin = async (userId) => {
    if (!confirm('Are you sure you want to promote this user to admin?')) return;
    setProcessing(`promote_${userId}`);
    try {
      const response = await adminUserApi.promoteToAdmin(userId);
      if (response.data.success) {
        alert('User promoted to admin successfully!');
        fetchUsers();
      }
    } catch (err) {
      alert('Failed to promote user: ' + (err.response?.data?.message || err.message));
    } finally {
      setProcessing(null);
    }
  };

  const handleDemoteToCustomer = async (userId) => {
    if (!confirm('Are you sure you want to demote this admin to customer?')) return;
    setProcessing(`demote_${userId}`);
    try {
      const response = await adminUserApi.demoteToCustomer(userId);
      if (response.data.success) {
        alert('User demoted to customer successfully!');
        fetchUsers();
      }
    } catch (err) {
      alert('Failed to demote user: ' + (err.response?.data?.message || err.message));
    } finally {
      setProcessing(null);
    }
  };

  const handleApprove = async (bookingId) => {
    setProcessing(bookingId);
    try {
      const response = await bookingApi.approveBooking(bookingId);
      if (response.data.success) {
        alert('Booking approved successfully!');
        fetchPendingBookings();
        fetchStats();
      }
    } catch (err) {
      alert('Failed to approve booking: ' + (err.response?.data?.message || err.message));
    } finally {
      setProcessing(null);
    }
  };

  const handleDecline = async (bookingId) => {
    if (!confirm('Are you sure you want to decline this booking request?')) return;
    
    setProcessing(bookingId);
    try {
      const response = await bookingApi.declineBooking(bookingId);
      if (response.data.success) {
        alert('Booking declined successfully!');
        fetchPendingBookings();
        fetchStats();
      }
    } catch (err) {
      alert('Failed to decline booking: ' + (err.response?.data?.message || err.message));
    } finally {
      setProcessing(null);
    }
  };

  const fetchCustomerHistory = async (userId) => {
    if (viewingCustomerId === userId) {
      setViewingCustomerId(null);
      setCustomerHistory(null);
      return;
    }
    setViewingCustomerId(userId);
    setProcessing('loading_history_' + userId);
    try {
      const response = await adminUserApi.getUserBookingHistory(userId);
      if (response.data.success) {
        setCustomerHistory(response.data.data);
      }
    } catch (err) {
      console.error('Failed to fetch customer history:', err);
    } finally {
      setProcessing(null);
    }
  };

  const handleUpdateBookingStatus = async (bookingId, newStatus) => {
    setProcessing(`status_${bookingId}`);
    try {
      const response = await adminBookingApi.updateBookingStatus(bookingId, newStatus);
      if (response.data.success) {
        alert('Booking status updated successfully!');
        fetchAllBookings();
        fetchStats();
      }
    } catch (err) {
      alert('Failed to update booking status: ' + (err.response?.data?.message || err.message));
    } finally {
      setProcessing(null);
    }
  };

  const getStatusBadge = (status) => {
    const colors = {
      PENDING: 'bg-yellow-100 text-yellow-800',
      CONFIRMED: 'bg-green-100 text-green-800',
      ACTIVE: 'bg-blue-100 text-blue-800',
      COMPLETED: 'bg-purple-100 text-purple-800',
      CANCELLED: 'bg-red-100 text-red-800'
    };
    return colors[status] || 'bg-gray-100 text-gray-800';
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

      {/* Quick Actions */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
        <Link to="/admin/vehicles" className="block btn-primary text-center">
          Manage Vehicles
        </Link>
        <button 
          onClick={() => {
            setShowAllBookings(!showAllBookings);
            if (!showAllBookings && allBookings.length === 0) {
              fetchAllBookings();
            }
          }}
          className="block w-full btn-secondary text-center"
        >
          {showAllBookings ? 'Hide' : 'View'} All Bookings
        </button>
        <button 
          onClick={() => {
            setShowPayments(!showPayments);
            if (!showPayments && payments.length === 0) {
              fetchPayments();
            }
          }}
          className="block w-full btn-secondary text-center"
        >
          {showPayments ? 'Hide' : 'View'} Payments
        </button>
        {isSuperAdmin && (
          <button 
            onClick={() => {
              setShowUserManagement(!showUserManagement);
              if (!showUserManagement && users.length === 0) {
                fetchUsers();
              }
            }}
            className="block w-full btn-primary text-center bg-purple-600 hover:bg-purple-700"
          >
            {showUserManagement ? 'Hide' : 'Manage'} Users
          </button>
        )}
      </div>

      {/* Pending Booking Requests */}
      <div className="card mb-8">
        <div className="flex justify-between items-center mb-4">
          <h3 className="text-xl font-bold">
            {isSuperAdmin ? 'All Pending Bookings (View Only)' : 'Pending Booking Requests'}
          </h3>
          <span className="bg-yellow-100 text-yellow-800 px-3 py-1 rounded-full text-sm font-medium">
            {pendingBookings.length} pending
          </span>
        </div>
        
        {pendingBookings.length === 0 ? (
          <p className="text-gray-500 text-center py-8">No pending booking requests</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b">
                  <th className="text-left py-3 px-4">Booking ID</th>
                  <th className="text-left py-3 px-4">Customer</th>
                  <th className="text-left py-3 px-4">Vehicle</th>
                  <th className="text-left py-3 px-4">Dates</th>
                  <th className="text-left py-3 px-4">Total</th>
                  <th className="text-left py-3 px-4">Status</th>
                  <th className="text-left py-3 px-4">Actions</th>
                </tr>
              </thead>
              <tbody>
                {pendingBookings.map((booking) => (
                  <React.Fragment key={booking.id}>
                    <tr className="border-b hover:bg-gray-50">
                      <td className="py-3 px-4">#{booking.id}</td>
                      <td className="py-3 px-4">
                        <button
                          onClick={() => fetchCustomerHistory(booking.userId)}
                          className="text-blue-600 hover:text-blue-800 underline font-medium"
                        >
                          User #{booking.userId}
                        </button>
                      </td>
                      <td className="py-3 px-4">{booking.vehicleName}</td>
                      <td className="py-3 px-4">
                        {booking.startDate} to {booking.endDate}
                      </td>
                      <td className="py-3 px-4">₹{booking.totalAmount}</td>
                      <td className="py-3 px-4">
                        <span className="bg-yellow-100 text-yellow-800 px-2 py-1 rounded text-sm">
                          {booking.status}
                        </span>
                      </td>
                      <td className="py-3 px-4">
                        {canManageBookings ? (
                          <div className="flex gap-2">
                            <button
                              onClick={() => handleApprove(booking.id)}
                              disabled={processing === booking.id}
                              className="px-3 py-1 bg-green-600 text-white rounded hover:bg-green-700 disabled:opacity-50 text-sm"
                            >
                              {processing === booking.id ? 'Processing...' : 'Approve'}
                            </button>
                            <button
                              onClick={() => handleDecline(booking.id)}
                              disabled={processing === booking.id}
                              className="px-3 py-1 bg-red-600 text-white rounded hover:bg-red-700 disabled:opacity-50 text-sm"
                            >
                              Decline
                            </button>
                          </div>
                        ) : (
                          <span className="text-gray-500 text-sm">View Only</span>
                        )}
                      </td>
                    </tr>
                    {viewingCustomerId === booking.userId && customerHistory && (
                      <tr>
                        <td colSpan="7" className="py-3 px-4 bg-blue-50">
                          <div className="ml-4">
                            <p className="font-semibold text-blue-800 mb-2">Customer Booking History (User #{booking.userId}):</p>
                            {customerHistory.length === 0 ? (
                              <p className="text-gray-500">No previous bookings</p>
                            ) : (
                              <div className="text-sm overflow-x-auto">
                                <table className="w-full">
                                  <thead>
                                    <tr className="text-left text-gray-600">
                                      <th className="py-1">Vehicle</th>
                                      <th className="py-1">Dates</th>
                                      <th className="py-1">Amount</th>
                                      <th className="py-1">Status</th>
                                    </tr>
                                  </thead>
                                  <tbody>
                                    {customerHistory.slice(0, 5).map((history) => (
                                      <tr key={history.id} className="border-b border-blue-100">
                                        <td className="py-1">{history.vehicleName}</td>
                                        <td className="py-1">{history.startDate} to {history.endDate}</td>
                                        <td className="py-1">₹{history.totalAmount}</td>
                                        <td className="py-1">
                                          <span className={`px-2 py-0.5 rounded text-xs ${
                                            history.status === 'COMPLETED' ? 'bg-green-100 text-green-800' :
                                            history.status === 'CANCELLED' ? 'bg-red-100 text-red-800' :
                                            history.status === 'CONFIRMED' ? 'bg-blue-100 text-blue-800' :
                                            'bg-yellow-100 text-yellow-800'
                                          }`}>
                                            {history.status}
                                          </span>
                                        </td>
                                      </tr>
                                    ))}
                                  </tbody>
                                </table>
                                {customerHistory.length > 5 && (
                                  <p className="text-gray-500 mt-1">+{customerHistory.length - 5} more bookings</p>
                                )}
                              </div>
                            )}
                          </div>
                        </td>
                      </tr>
                    )}
                  </React.Fragment>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* All Bookings Section */}
      {showAllBookings && (
        <div className="card mb-8">
          <div className="flex justify-between items-center mb-4">
            <h3 className="text-xl font-bold">
              {isSuperAdmin ? 'All Platform Bookings (View Only)' : 'All Bookings'}
            </h3>
            <span className="bg-blue-100 text-blue-800 px-3 py-1 rounded-full text-sm font-medium">
              {allBookings.length} bookings
            </span>
          </div>
          
          {processing === 'loading_bookings' ? (
            <p className="text-gray-500 text-center py-8">Loading bookings...</p>
          ) : allBookings.length === 0 ? (
            <p className="text-gray-500 text-center py-8">No bookings found</p>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left py-3 px-2">ID</th>
                    <th className="text-left py-3 px-2">Customer</th>
                    <th className="text-left py-3 px-2">Vehicle</th>
                    <th className="text-left py-3 px-2">Dates</th>
                    <th className="text-left py-3 px-2">Total</th>
                    <th className="text-left py-3 px-2">Status</th>
                    <th className="text-left py-3 px-2">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {allBookings.map((booking) => (
                    <tr key={booking.id} className="border-b hover:bg-gray-50">
                      <td className="py-3 px-2">#{booking.id}</td>
                      <td className="py-3 px-2">User #{booking.userId}</td>
                      <td className="py-3 px-2">{booking.vehicleName}</td>
                      <td className="py-3 px-2">
                        {booking.startDate} to {booking.endDate}
                      </td>
                      <td className="py-3 px-2">₹{booking.totalAmount}</td>
                      <td className="py-3 px-2">
                        <span className={`px-2 py-1 rounded text-xs ${getStatusBadge(booking.status)}`}>
                          {booking.status}
                        </span>
                      </td>
                      <td className="py-3 px-2">
                        {canManageBookings ? (
                          <select
                            value={booking.status}
                            onChange={(e) => handleUpdateBookingStatus(booking.id, e.target.value)}
                            disabled={processing === `status_${booking.id}`}
                            className="px-2 py-1 border rounded text-sm disabled:opacity-50"
                          >
                            <option value="PENDING">PENDING</option>
                            <option value="CONFIRMED">CONFIRMED</option>
                            <option value="ACTIVE">ACTIVE</option>
                            <option value="COMPLETED">COMPLETED</option>
                            <option value="CANCELLED">CANCELLED</option>
                          </select>
                        ) : (
                          <span className={`px-2 py-1 rounded text-xs ${getStatusBadge(booking.status)}`}>
                            {booking.status}
                          </span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* Payments Section */}
      {showPayments && (
        <div className="card mb-8">
          <div className="flex justify-between items-center mb-4">
            <h3 className="text-xl font-bold">All Payments</h3>
            <span className="bg-green-100 text-green-800 px-3 py-1 rounded-full text-sm font-medium">
              {payments.length} payments
            </span>
          </div>
          
          {processing === 'loading_payments' ? (
            <p className="text-gray-500 text-center py-8">Loading payments...</p>
          ) : payments.length === 0 ? (
            <p className="text-gray-500 text-center py-8">No payments found. Payments are created when a customer completes payment after booking is confirmed.</p>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left py-3 px-2">ID</th>
                    <th className="text-left py-3 px-2">Booking</th>
                    <th className="text-left py-3 px-2">User</th>
                    <th className="text-left py-3 px-2">Amount</th>
                    <th className="text-left py-3 px-2">Tax</th>
                    <th className="text-left py-3 px-2">Method</th>
                    <th className="text-left py-3 px-2">Transaction ID</th>
                    <th className="text-left py-3 px-2">Status</th>
                    <th className="text-left py-3 px-2">Date</th>
                  </tr>
                </thead>
                <tbody>
                  {payments.map((payment) => (
                    <tr key={payment.id} className="border-b hover:bg-gray-50">
                      <td className="py-3 px-2">#{payment.id}</td>
                      <td className="py-3 px-2">#{payment.bookingId}</td>
                      <td className="py-3 px-2">#{payment.userId}</td>
                      <td className="py-3 px-2">₹{payment.amount}</td>
                      <td className="py-3 px-2">₹{payment.taxAmount || 0}</td>
                      <td className="py-3 px-2">{payment.paymentMethod || 'N/A'}</td>
                      <td className="py-3 px-2 text-xs font-mono">{payment.transactionId || 'N/A'}</td>
                      <td className="py-3 px-2">
                        <span className={`px-2 py-1 rounded text-xs ${
                          payment.status === 'COMPLETED' ? 'bg-green-100 text-green-800' :
                          payment.status === 'PENDING' ? 'bg-yellow-100 text-yellow-800' :
                          payment.status === 'FAILED' ? 'bg-red-100 text-red-800' :
                          payment.status === 'REFUNDED' ? 'bg-purple-100 text-purple-800' :
                          'bg-gray-100 text-gray-800'
                        }`}>
                          {payment.status}
                        </span>
                      </td>
                      <td className="py-3 px-2 text-sm">{payment.paymentDate ? new Date(payment.paymentDate).toLocaleDateString() : 'N/A'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* User Management Section (Super Admin Only) */}
      {isSuperAdmin && showUserManagement && (
        <div className="card mb-8">
          <div className="flex justify-between items-center mb-4">
            <h3 className="text-xl font-bold">User Management</h3>
            <span className="bg-purple-100 text-purple-800 px-3 py-1 rounded-full text-sm font-medium">
              {users.length} users
            </span>
          </div>

          {userLoading ? (
            <p className="text-gray-500 text-center py-8">Loading users...</p>
          ) : users.length === 0 ? (
            <p className="text-gray-500 text-center py-8">No users found</p>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left py-3 px-2">ID</th>
                    <th className="text-left py-3 px-2">Name</th>
                    <th className="text-left py-3 px-2">Email</th>
                    <th className="text-left py-3 px-2">Phone</th>
                    <th className="text-left py-3 px-2">Role</th>
                    <th className="text-left py-3 px-2">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map((user) => (
                    <tr key={user.id} className="border-b hover:bg-gray-50">
                      <td className="py-3 px-2">#{user.id}</td>
                      <td className="py-3 px-2">
                        {editingUser === user.id ? (
                          <div className="flex gap-2">
                            <input
                              type="text"
                              value={editFormData.firstName}
                              onChange={(e) => setEditFormData({...editFormData, firstName: e.target.value})}
                              className="border rounded px-2 py-1 w-24"
                              placeholder="First Name"
                            />
                            <input
                              type="text"
                              value={editFormData.lastName}
                              onChange={(e) => setEditFormData({...editFormData, lastName: e.target.value})}
                              className="border rounded px-2 py-1 w-24"
                              placeholder="Last Name"
                            />
                          </div>
                        ) : (
                          <span>{(user.firstName || '') + ' ' + (user.lastName || '')}</span>
                        )}
                      </td>
                      <td className="py-3 px-2">
                        {editingUser === user.id ? (
                          <input
                            type="email"
                            value={editFormData.email}
                            onChange={(e) => setEditFormData({...editFormData, email: e.target.value})}
                            className="border rounded px-2 py-1 w-full"
                            placeholder="Email"
                          />
                        ) : (
                          user.email
                        )}
                      </td>
                      <td className="py-3 px-2">
                        {editingUser === user.id ? (
                          <input
                            type="text"
                            value={editFormData.phone}
                            onChange={(e) => setEditFormData({...editFormData, phone: e.target.value})}
                            className="border rounded px-2 py-1 w-full"
                            placeholder="Phone"
                          />
                        ) : (
                          user.phone || 'N/A'
                        )}
                      </td>
                      <td className="py-3 px-2">
                        <span className={`px-2 py-1 rounded text-xs ${
                          user.role === 'SUPER_ADMIN' ? 'bg-red-100 text-red-800' :
                          user.role === 'ADMIN' ? 'bg-purple-100 text-purple-800' :
                          user.role === 'ADMIN_VEHICLE_OWNER' ? 'bg-blue-100 text-blue-800' :
                          'bg-gray-100 text-gray-800'
                        }`}>
                          {user.role}
                        </span>
                      </td>
                      <td className="py-3 px-2">
                        {user.role !== 'SUPER_ADMIN' && (
                          <div className="flex flex-wrap gap-1">
                            {editingUser === user.id ? (
                              <>
                                <button
                                  onClick={() => handleSaveUser(user.id)}
                                  disabled={processing === `save_${user.id}`}
                                  className="px-2 py-1 bg-green-600 text-white rounded hover:bg-green-700 disabled:opacity-50 text-xs"
                                >
                                  {processing === `save_${user.id}` ? 'Saving...' : 'Save'}
                                </button>
                                <button
                                  onClick={() => setEditingUser(null)}
                                  className="px-2 py-1 bg-gray-500 text-white rounded hover:bg-gray-600 text-xs"
                                >
                                  Cancel
                                </button>
                              </>
                            ) : (
                              <>
                                <button
                                  onClick={() => handleEditUser(user)}
                                  className="px-2 py-1 bg-blue-600 text-white rounded hover:bg-blue-700 text-xs"
                                >
                                  Edit
                                </button>
                                {user.role === 'CUSTOMER' && (
                                  <button
                                    onClick={() => handlePromoteToAdmin(user.id)}
                                    disabled={processing === `promote_${user.id}`}
                                    className="px-2 py-1 bg-purple-600 text-white rounded hover:bg-purple-700 disabled:opacity-50 text-xs"
                                  >
                                    {processing === `promote_${user.id}` ? 'Promoting...' : 'Promote'}
                                  </button>
                                )}
                                {user.role === 'ADMIN' && (
                                  <button
                                    onClick={() => handleDemoteToCustomer(user.id)}
                                    disabled={processing === `demote_${user.id}`}
                                    className="px-2 py-1 bg-orange-600 text-white rounded hover:bg-orange-700 disabled:opacity-50 text-xs"
                                  >
                                    {processing === `demote_${user.id}` ? 'Demoting...' : 'Demote'}
                                  </button>
                                )}
                                <button
                                  onClick={() => handleDeleteUser(user.id)}
                                  disabled={processing === `delete_${user.id}`}
                                  className="px-2 py-1 bg-red-600 text-white rounded hover:bg-red-700 disabled:opacity-50 text-xs"
                                >
                                  {processing === `delete_${user.id}` ? 'Deleting...' : 'Delete'}
                                </button>
                              </>
                            )}
                          </div>
                        )}
                        {user.role === 'SUPER_ADMIN' && (
                          <span className="text-gray-500 text-xs">Cannot modify</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default AdminDashboard;
