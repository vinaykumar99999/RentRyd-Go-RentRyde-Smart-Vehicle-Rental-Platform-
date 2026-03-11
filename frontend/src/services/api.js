import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
      console.log('[DEBUG] Token attached to request:', config.url, 'Token:', token.substring(0, 20) + '...');
    } else {
      console.log('[DEBUG] No token found for request:', config.url);
      console.log('[DEBUG] Available localStorage keys:', Object.keys(localStorage));
    }
    console.log('[DEBUG] Making request to:', config.baseURL + config.url);
    return config;
  },
  (error) => Promise.reject(error)
);

// Handle responses - don't auto-logout on 401 for GET requests
// Let individual pages handle auth errors gracefully
api.interceptors.response.use(
  (response) => {
    console.log('[v0] Response received:', response.status, response.config.url);
    return response;
  },
  (error) => {
    console.error('[v0] API Error:', error.response?.status, error.config?.url, error.response?.data);
    
    // For 401 errors, just reject the promise without auto-logout
    // Let individual components/pages handle the auth error as needed
    if (error.response?.status === 401) {
      // Optionally notify about auth issues, but don't force logout
      console.warn('[v0] Authentication issue detected - will be handled by the calling component');
    }
    return Promise.reject(error);
  }
);

// Helper function to upload files
api.uploadFile = async (endpoint, file, onProgress) => {
  const formData = new FormData();
  formData.append('file', file);
  
  return axios.post(`${API_BASE_URL}${endpoint}`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
      Authorization: `Bearer ${localStorage.getItem('authToken')}`,
    },
    onUploadProgress: onProgress,
  });
};

// Booking API methods
export const bookingApi = {
  getPendingBookings: () => api.get('/bookings/pending'),
  approveBooking: (id) => api.post(`/bookings/${id}/approve`),
  declineBooking: (id) => api.post(`/bookings/${id}/decline`),
};

// Admin User Management API methods (for Super Admin)
export const adminUserApi = {
  getAllUsers: () => api.get('/admin/users'),
  getUserById: (userId) => api.get(`/admin/users/${userId}`),
  updateUser: (userId, userData) => api.put(`/admin/users/${userId}`, userData),
  deleteUser: (userId) => api.delete(`/admin/users/${userId}`),
  updateUserRole: (userId, role) => api.put(`/admin/users/${userId}/role?role=${role}`),
  promoteToAdmin: (userId) => api.post(`/admin/users/${userId}/promote`),
  demoteToCustomer: (userId) => api.post(`/admin/users/${userId}/demote`),
  getUserBookingHistory: (userId) => api.get(`/admin/users/${userId}/bookings`),
  approveRequest: (notificationId) => api.post(`/api/notifications/${notificationId}/approve-request`),
  declineRequest: (notificationId) => api.post(`/api/notifications/${notificationId}/decline-request`),
};

// Admin Booking API methods
export const adminBookingApi = {
  getAllBookings: () => api.get('/admin/bookings'),
  updateBookingStatus: (bookingId, status) => api.put(`/admin/bookings/${bookingId}/status?status=${status}`),
};

// Admin Payment API methods
export const adminPaymentApi = {
  getAllPayments: () => api.get('/admin/payments'),
};

// Admin Reports API methods
export const adminReportsApi = {
  getReports: () => api.get('/admin/reports'),
};

// Vehicle API methods for admin
export const vehicleApi = {
  updateStatus: (vehicleId, status) => api.put(`/vehicles/${vehicleId}/status?status=${status}`),
  checkDeletionEligibility: (vehicleId) => api.get(`/vehicles/${vehicleId}/deletion-eligibility`),
  forceDelete: (vehicleId) => api.delete(`/vehicles/${vehicleId}/force`),
};

// Notification API methods
export const notificationApi = {
  getNotifications: () => api.get('/api/notifications/fetch-and-read'),
  getUnreadNotifications: () => api.get('/api/notifications/unread'),
  getUnreadCount: () => api.get('/api/notifications/unread-count'),
  markAsRead: (notificationId) => api.put(`/api/notifications/${notificationId}/read`),
  markAllAsRead: () => api.put('/api/notifications/read-all'),
  deleteNotification: (notificationId) => api.delete(`/api/notifications/${notificationId}`),
  requestAdminRole: (message) => api.post('/api/notifications/admin-request', { message }),
  approveRequest: (notificationId) => api.post(`/api/notifications/${notificationId}/approve-request`),
  declineRequest: (notificationId) => api.post(`/api/notifications/${notificationId}/decline-request`),
};

// Image Migration API methods
export const imageApi = {
  migrateImageUrls: () => api.post('/api/upload/migrate-images'),
};

export default api;
