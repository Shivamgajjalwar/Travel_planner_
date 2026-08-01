import { apiRequest } from './client.js';

export function getAdminDashboard() {
  return apiRequest('/admin/dashboard');
}

export function getRecentActivity() {
  return apiRequest('/admin/recent-activity');
}

const query = (values) => Object.entries(values).filter(([, value]) => value !== '' && value !== null && value !== undefined).map(([key, value]) => `${key}=${encodeURIComponent(value)}`).join('&');
export const getAdminUsers = (params) => apiRequest(`/admin/users?${query(params)}`).then(response => response.data);
export const searchAdminUsers = (params) => apiRequest(`/admin/users/search?${query(params)}`).then(response => response.data);
export const filterAdminUsers = (params) => apiRequest(`/admin/users/filter?${query(params)}`).then(response => response.data);
export const getAdminUser = (id) => apiRequest(`/admin/users/${id}`).then(response => response.data);
export const updateAdminUserStatus = (id, enabled) => apiRequest(`/admin/users/${id}/status`, { method: 'PATCH', body: JSON.stringify({ enabled }) }).then(response => response.data);
export const deleteAdminUser = (id) => apiRequest(`/admin/users/${id}`, { method: 'DELETE' });
export const getAdminTrips = (params) => apiRequest(`/admin/trips?${query(params)}`).then(response => response.data);
export const getAdminTrip = (id) => apiRequest(`/admin/trips/${id}`).then(response => response.data);
export const updateAdminTripStatus = (id, status) => apiRequest(`/admin/trips/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }).then(response => response.data);
export const duplicateAdminTrip = (id) => apiRequest(`/admin/trips/${id}/duplicate`, { method: 'POST' }).then(response => response.data);
export const deleteAdminTrip = (id) => apiRequest(`/admin/trips/${id}`, { method: 'DELETE' });
export const getAdminBookings = (params) => apiRequest(`/admin/bookings?${query(params)}`).then(response => response.data);
export const getAdminBooking = (id) => apiRequest(`/admin/bookings/${id}`).then(response => response.data);
export const updateAdminBookingStatus = (id, status) => apiRequest(`/admin/bookings/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }).then(response => response.data);
export const deleteAdminBooking = (id) => apiRequest(`/admin/bookings/${id}`, { method: 'DELETE' });
export const getReportOverview = () => apiRequest('/admin/reports/overview').then(response => response.data);
export const getMonthlyReports = () => apiRequest('/admin/reports/monthly').then(response => response.data);
export const getPopularDestinations = () => apiRequest('/admin/reports/popular-destinations').then(response => response.data);
export const getBudgetSummary = () => apiRequest('/admin/reports/budget-summary').then(response => response.data);
export const getAdminProfile = () => apiRequest('/admin/profile').then(response => response.data);
export const updateAdminProfile = (data) => apiRequest('/admin/profile', { method: 'PUT', body: JSON.stringify(data) }).then(response => response.data);
export const changeAdminPassword = (data) => apiRequest('/admin/change-password', { method: 'PUT', body: JSON.stringify(data) });
export const getSystemSettings = () => apiRequest('/admin/settings').then(response => response.data);
export const updateSystemSettings = (data) => apiRequest('/admin/settings', { method: 'PUT', body: JSON.stringify(data) }).then(response => response.data);
export const getAdminPayments = (params) => apiRequest(`/admin/payments?${query(params)}`).then(response => response.data);
export const getAdminPayment = (id) => apiRequest(`/admin/payments/${encodeURIComponent(id)}`).then(response => response.data);
export const getAdminPaymentAnalytics = () => apiRequest('/admin/payments/analytics').then(response => response.data);
export const exportAdminPayments = (params) => apiRequest(`/admin/payments/export?${query(params)}`, { responseType: 'blob' });
