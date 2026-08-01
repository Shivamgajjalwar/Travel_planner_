import { apiRequest } from './client.js';

const unwrap = (response) => response?.data ?? response;

export const getBudgetByTripId = (tripId) => unwrap(apiRequest(`/budgets/${tripId}`));
export const createBudget = (payload) => unwrap(apiRequest('/budgets', { method: 'POST', body: JSON.stringify(payload) }));
export const updateBudget = (id, payload) => unwrap(apiRequest(`/budgets/${id}`, { method: 'PUT', body: JSON.stringify(payload) }));
