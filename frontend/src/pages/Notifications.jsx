import React, { useState, useEffect } from 'react';
import { notificationApi, adminUserApi } from '../services/api';
import authService from '../services/auth';

const Notifications = () => {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [filter, setFilter] = useState('all'); // 'all', 'unread'
  const [actionLoading, setActionLoading] = useState(null);

  const user = authService.getUser();
  const isSuperAdmin = user?.role === 'SUPER_ADMIN';

  useEffect(() => {
    fetchNotifications();
  }, [filter]);

  const fetchNotifications = async () => {
    try {
      setLoading(true);
      const response = filter === 'unread' 
        ? await notificationApi.getUnreadNotifications()
        : await notificationApi.getNotifications();
      
      if (response.data.success) {
        setNotifications(response.data.data || []);
      } else {
        setError(response.data.message || 'Failed to load notifications');
      }
    } catch (err) {
      // Handle errors - don't auto-logout on 401, just show error
      setError(err.response?.data?.message || 'Failed to load notifications');
      console.error('Error fetching notifications:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleMarkAsRead = async (notificationId) => {
    try {
      await notificationApi.markAsRead(notificationId);
      setNotifications(notifications.map(notif => 
        notif.id === notificationId ? { ...notif, isRead: true } : notif
      ));
    } catch (err) {
      console.error('Error marking notification as read:', err);
    }
  };

  const handleMarkAllAsRead = async () => {
    try {
      await notificationApi.markAllAsRead();
      setNotifications(notifications.map(notif => ({ ...notif, isRead: true })));
    } catch (err) {
      console.error('Error marking all as read:', err);
    }
  };

  const handleDelete = async (notificationId) => {
    try {
      await notificationApi.deleteNotification(notificationId);
      setNotifications(notifications.filter(notif => notif.id !== notificationId));
    } catch (err) {
      console.error('Error deleting notification:', err);
    }
  };

  const handleApproveRequest = async (notificationId) => {
    try {
      setActionLoading(notificationId);
      await adminUserApi.approveRequest(notificationId);
      // Refresh notifications to see updated status
      await fetchNotifications();
    } catch (err) {
      console.error('Error approving request:', err);
      setError(err.response?.data?.message || 'Failed to approve request');
    } finally {
      setActionLoading(null);
    }
  };

  const handleDeclineRequest = async (notificationId) => {
    try {
      setActionLoading(notificationId);
      await adminUserApi.declineRequest(notificationId);
      // Refresh notifications to see updated status
      await fetchNotifications();
    } catch (err) {
      console.error('Error declining request:', err);
      setError(err.response?.data?.message || 'Failed to decline request');
    } finally {
      setActionLoading(null);
    }
  };

  const getNotificationIcon = (type) => {
    switch (type) {
      case 'VEHICLE_DELETED':
        return '🚗';
      case 'VEHICLE_MAINTENANCE':
        return '🔧';
      case 'BOOKING_CANCELLED':
        return '❌';
      case 'BOOKING_CONFIRMED':
        return '✅';
      case 'BOOKING_STATUS_CHANGED':
        return '📋';
      case 'REFUND_PROCESSED':
        return '💰';
      case 'ADMIN_REQUEST':
        return '👤';
      case 'ADMIN_REQUEST_APPROVED':
        return '🎉';
      case 'ADMIN_REQUEST_DECLINED':
        return '😔';
      case 'SYSTEM':
      default:
        return '📢';
    }
  };

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now - date;
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 1) return 'Just now';
    if (diffMins < 60) return `${diffMins} min ago`;
    if (diffHours < 24) return `${diffHours} hour${diffHours > 1 ? 's' : ''} ago`;
    if (diffDays < 7) return `${diffDays} day${diffDays > 1 ? 's' : ''} ago`;
    return date.toLocaleDateString();
  };

  const unreadCount = notifications.filter(n => !n.isRead).length;

  if (loading) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="flex justify-center items-center h-64">
          <div className="text-lg">Loading notifications...</div>
        </div>
      </div>
    );
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <div className="max-w-3xl mx-auto">
        {/* Header */}
        <div className="flex justify-between items-center mb-6">
          <div>
            <h1 className="text-2xl font-bold">Notifications</h1>
            <p className="text-gray-600">Welcome, {user?.name || user?.email}</p>
          </div>
          {unreadCount > 0 && (
            <button
              onClick={handleMarkAllAsRead}
              className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
            >
              Mark All as Read
            </button>
          )}
        </div>

        {/* Error Message */}
        {error && (
          <div className="mb-4 p-4 bg-red-100 border border-red-400 text-red-700 rounded-lg">
            {error}
          </div>
        )}

        {/* Filter Tabs */}
        <div className="flex gap-2 mb-6">
          <button
            onClick={() => setFilter('all')}
            className={`px-4 py-2 rounded-lg transition-colors ${
              filter === 'all' 
                ? 'bg-blue-600 text-white' 
                : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
            }`}
          >
            All ({notifications.length})
          </button>
          <button
            onClick={() => setFilter('unread')}
            className={`px-4 py-2 rounded-lg transition-colors ${
              filter === 'unread' 
                ? 'bg-blue-600 text-white' 
                : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
            }`}
          >
            Unread ({unreadCount})
          </button>
        </div>

        {/* Notifications List */}
        <div className="space-y-4">
          {notifications.length === 0 ? (
            <div className="text-center py-12 bg-gray-50 rounded-lg">
              <div className="text-4xl mb-4">🔔</div>
              <p className="text-gray-600">No notifications yet</p>
            </div>
          ) : (
            notifications.map((notification) => (
              <div
                key={notification.id}
                className={`p-4 rounded-lg border transition-all ${
                  notification.isRead 
                    ? 'bg-white border-gray-200' 
                    : 'bg-blue-50 border-blue-200'
                }`}
              >
                <div className="flex items-start gap-4">
                  {/* Icon */}
                  <div className="text-2xl flex-shrink-0">
                    {getNotificationIcon(notification.type)}
                  </div>
                  
                  {/* Content */}
                  <div className="flex-grow">
                    <div className="flex items-center gap-2 mb-1">
                      <h3 className={`font-semibold ${
                        notification.isRead ? 'text-gray-700' : 'text-gray-900'
                      }`}>
                        {notification.title}
                      </h3>
                      {!notification.isRead && (
                        <span className="px-2 py-0.5 text-xs bg-blue-600 text-white rounded-full">
                          New
                        </span>
                      )}
                    </div>
                    <p className="text-gray-600 text-sm mb-2">
                      {notification.message}
                    </p>
                    
                    {/* Related Info */}
                    {notification.relatedBookingId && (
                      <p className="text-sm text-gray-500">
                        Booking ID: #{notification.relatedBookingId}
                      </p>
                    )}
                    {notification.refundAmount && (
                      <p className="text-sm text-green-600 font-medium">
                        Refund: ₹{notification.refundAmount}
                      </p>
                    )}
                    
                    {/* Admin Request Actions (only for SUPER_ADMIN with pending requests) */}
                    {isSuperAdmin && notification.type === 'ADMIN_REQUEST' && notification.requestStatus === 'PENDING' && (
                      <div className="flex gap-2 mt-3">
                        <button
                          onClick={() => handleApproveRequest(notification.id)}
                          disabled={actionLoading === notification.id}
                          className="px-3 py-1 bg-green-600 text-white text-sm rounded hover:bg-green-700 disabled:opacity-50"
                        >
                          {actionLoading === notification.id ? 'Approving...' : 'Approve'}
                        </button>
                        <button
                          onClick={() => handleDeclineRequest(notification.id)}
                          disabled={actionLoading === notification.id}
                          className="px-3 py-1 bg-red-600 text-white text-sm rounded hover:bg-red-700 disabled:opacity-50"
                        >
                          {actionLoading === notification.id ? 'Declining...' : 'Decline'}
                        </button>
                      </div>
                    )}
                    
                    {/* Request Status Display */}
                    {notification.type === 'ADMIN_REQUEST' && notification.requestStatus && notification.requestStatus !== 'PENDING' && (
                      <p className={`text-sm font-medium mt-2 ${
                        notification.requestStatus === 'APPROVED' ? 'text-green-600' : 
                        notification.requestStatus === 'DECLINED' ? 'text-red-600' : 'text-gray-600'
                      }`}>
                        Request Status: {notification.requestStatus}
                      </p>
                    )}
                    
                    <p className="text-xs text-gray-400 mt-2">
                      {formatDate(notification.createdAt)}
                    </p>
                  </div>

                  {/* Actions */}
                  <div className="flex flex-col gap-2">
                    {!notification.isRead && (
                      <button
                        onClick={() => handleMarkAsRead(notification.id)}
                        className="text-sm text-blue-600 hover:text-blue-800"
                      >
                        Mark as read
                      </button>
                    )}
                    <button
                      onClick={() => handleDelete(notification.id)}
                      className="text-sm text-red-600 hover:text-red-800"
                    >
                      Delete
                    </button>
                  </div>
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
};

export default Notifications;
