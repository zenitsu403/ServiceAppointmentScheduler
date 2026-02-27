import axios from 'axios';

// Base API URL - update this to match your backend
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

// Create axios instance with default config
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Unauthorized - clear token and redirect to login
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth API
export const authAPI = {
  login: (credentials) => api.post('/auth/login', credentials),
  register: (userData) => api.post('/auth/register', userData),
  health: () => api.get('/auth/health'),
};

// Customer API
export const customerAPI = {
  getAll: () => api.get('/customers'),
  getById: (id) => api.get(`/customers/${id}`),
  create: (customer) => api.post('/customers', customer),
  update: (id, customer) => api.put(`/customers/${id}`, customer),
  delete: (id) => api.delete(`/customers/${id}`),
  search: (query) => api.get(`/customers/search?query=${query}`),
};

// Vehicle API
export const vehicleAPI = {
  getAll: () => api.get('/vehicles'),
  getById: (id) => api.get(`/vehicles/${id}`),
  getByCustomer: (customerId) => api.get(`/vehicles/customer/${customerId}`),
  create: (vehicle) => api.post('/vehicles', vehicle),
  update: (id, vehicle) => api.put(`/vehicles/${id}`, vehicle),
  delete: (id) => api.delete(`/vehicles/${id}`),
};

// Appointment API
export const appointmentAPI = {
  getAll: () => api.get('/appointments'),
  getById: (id) => api.get(`/appointments/${id}`),
  getByCustomer: (customerId) => api.get(`/appointments/customer/${customerId}`),
  getByDateRange: (startDate, endDate) =>
    api.get(`/appointments/date-range?startDate=${startDate}&endDate=${endDate}`),
  create: (appointment) => api.post('/appointments', appointment),
  updateStatus: (id, status) => api.patch(`/appointments/${id}/status?status=${status}`),
  delete: (id) => api.delete(`/appointments/${id}`),
};

// Chat API
export const chatAPI = {
  sendMessage: (message, sessionId = null) => 
    api.post('/chat', { message, sessionId }),
  clearSession: (sessionId) => api.delete(`/chat/session/${sessionId}`),
  health: () => api.get('/chat/health'),
};

export default api;

