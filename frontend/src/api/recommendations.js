import { apiRequest } from './client.js';

const unwrap = (response) => response?.data ?? response;
export const getRecommendations = (payload) => unwrap(apiRequest('/recommendations', { method: 'POST', body: JSON.stringify(payload) }));
