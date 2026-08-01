import { apiRequest } from './client.js';
const unwrap = (response) => response?.data ?? response;
export const getMyBookings = async () => unwrap(await apiRequest('/bookings/user')) || [];
export const getBookingsByTrip = async (tripId) => unwrap(await apiRequest(`/bookings/trip/${tripId}`)) || [];
export const createBooking = async (payload) => unwrap(await apiRequest('/bookings', { method: 'POST', body: JSON.stringify(payload) }));
export const getBooking = async (id) => unwrap(await apiRequest(`/bookings/${id}`));
export const cancelBooking = async (id) => unwrap(await apiRequest(`/bookings/${id}/cancel`, { method: 'PUT' }));
export const confirmBooking = async (id) => unwrap(await apiRequest(`/bookings/${id}/confirm`, { method: 'POST' }));
