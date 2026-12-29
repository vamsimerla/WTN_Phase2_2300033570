import axios from 'axios';

const API_BASE = import.meta.env.VITE_API_BASE_URL || '';

export const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
  timeout: 12000,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('novacart_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const message =
      error.response?.data?.message ||
      error.response?.data?.error ||
      (error.code === 'ECONNABORTED'
        ? 'Request timed out. Please ensure the backend services are running.'
        : error.message || 'An unexpected error occurred.');
    return Promise.reject(new Error(message));
  }
);

export const authApi = {
  register: (payload) => api.post('/api/auth/register', payload).then((r) => r.data),
  login: (payload) => api.post('/api/auth/login', payload).then((r) => r.data),
  me: () => api.get('/api/auth/me').then((r) => r.data),
  adminUsers: () => api.get('/api/auth/admin/users').then((r) => r.data),
};

export const userApi = {
  getProfile: (userId) => api.get(`/api/users/${userId}`).then((r) => r.data),
  updateProfile: (userId, payload) => api.put(`/api/users/${userId}`, payload).then((r) => r.data),
  getAddresses: (userId) => api.get(`/api/addresses/${userId}`).then((r) => r.data),
  addAddress: (userId, payload) => api.post(`/api/addresses/${userId}`, payload).then((r) => r.data),
  deleteAddress: (userId, addressId) => api.delete(`/api/addresses/${userId}/${addressId}`),
  getWishlist: (userId) => api.get(`/api/wishlist/${userId}`).then((r) => r.data),
  addWishlist: (userId, productId) => api.post(`/api/wishlist/${userId}/${productId}`).then((r) => r.data),
  removeWishlist: (userId, productId) => api.delete(`/api/wishlist/${userId}/${productId}`),
};

export const catalogApi = {
  listProducts: (params = {}) => api.get('/api/products', { params }).then((r) => r.data),
  featured: () => api.get('/api/products/featured').then((r) => r.data),
  batch: (ids) => api.get('/api/products/batch', { params: { ids: ids.join(',') } }).then((r) => r.data),
  getProduct: (id) => api.get(`/api/products/${id}`).then((r) => r.data),
  createProduct: (payload) => api.post('/api/products', payload).then((r) => r.data),
  updateProduct: (id, payload) => api.put(`/api/products/${id}`, payload).then((r) => r.data),
  deleteProduct: (id) => api.delete(`/api/products/${id}`),
  listCategories: () => api.get('/api/categories').then((r) => r.data),
  createCategory: (payload) => api.post('/api/categories', payload).then((r) => r.data),
  updateCategory: (id, payload) => api.put(`/api/categories/${id}`, payload).then((r) => r.data),
  deleteCategory: (id) => api.delete(`/api/categories/${id}`),
  getReviews: (productId) => api.get(`/api/products/${productId}/reviews`).then((r) => r.data),
  addReview: (productId, payload) => api.post(`/api/products/${productId}/reviews`, payload).then((r) => r.data),
};

export const inventoryApi = {
  listAll: () => api.get('/api/inventory').then((r) => r.data),
  lowStock: () => api.get('/api/inventory/low-stock').then((r) => r.data),
  update: (productId, payload) => api.put(`/api/inventory/${productId}`, payload).then((r) => r.data),
};

export const cartApi = {
  getCart: (userId) => api.get(`/api/cart/${userId}`).then((r) => r.data),
  addItem: (userId, payload) => api.post(`/api/cart/${userId}/items`, payload).then((r) => r.data),
  updateQty: (userId, productId, quantity) =>
    api.put(`/api/cart/${userId}/items/${productId}`, { quantity }).then((r) => r.data),
  removeItem: (userId, productId) => api.delete(`/api/cart/${userId}/items/${productId}`).then((r) => r.data),
  clear: (userId) => api.delete(`/api/cart/${userId}`).then((r) => r.data),
};

export const orderApi = {
  listAll: () => api.get('/api/orders').then((r) => r.data),
  byUser: (userId) => api.get(`/api/orders/user/${userId}`).then((r) => r.data),
  getById: (id) => api.get(`/api/orders/${id}`).then((r) => r.data),
  place: (payload) => api.post('/api/orders', payload).then((r) => r.data),
  updateStatus: (id, payload) => api.patch(`/api/orders/${id}/status`, payload).then((r) => r.data),
  adminSummary: () => api.get('/api/orders/summary/admin').then((r) => r.data),
};

export const deliveryApi = {
  byOrder: (orderId) => api.get(`/api/deliveries/order/${orderId}`).then((r) => r.data),
  byTracking: (trackingNumber) => api.get(`/api/deliveries/track/${trackingNumber}`).then((r) => r.data),
};

export const paymentApi = {
  byUser: (userId) => api.get(`/api/payments/user/${userId}`).then((r) => r.data),
  byOrder: (orderId) => api.get(`/api/payments/order/${orderId}`).then((r) => r.data),
};

export const notificationApi = {
  byUser: (userId) => api.get(`/api/notifications/user/${userId}`).then((r) => r.data),
};
