import { apiRequest } from './client.js';

const unwrap = (response) => response?.data ?? response;

export const getExpensesByTripId = async (tripId) => unwrap(await apiRequest(`/expenses/${tripId}`)) || [];
export const createExpense = (payload) => unwrap(apiRequest('/expenses', { method: 'POST', body: JSON.stringify(payload) }));
export const updateExpense = (id, payload) => unwrap(apiRequest(`/expenses/${id}`, { method: 'PUT', body: JSON.stringify(payload) }));
export const deleteExpense = (id) => apiRequest(`/expenses/${id}`, { method: 'DELETE' });
