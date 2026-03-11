import api from './api';

export const authService = {
  register: (email, password, firstName, lastName, phone, address, role) => {
    return api.post('/auth/register', {
      email,
      password,
      firstName,
      lastName,
      phone,
      address,
      role
    });
  },

  login: (email, password) => {
    return api.post('/auth/login', { email, password });
  },

  logout: () => {
    localStorage.removeItem('authToken');
    localStorage.removeItem('user');
  },

  getAuthToken: () => localStorage.getItem('authToken'),
  
  getUser: () => {
    const user = localStorage.getItem('user');
    return user ? JSON.parse(user) : null;
  },

  setAuthData: (token, user) => {
    localStorage.setItem('authToken', token);
    localStorage.setItem('user', JSON.stringify(user));
  },

  isAuthenticated: () => !!localStorage.getItem('authToken'),
};

export default authService;
