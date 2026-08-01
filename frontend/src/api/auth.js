import { apiRequest } from './client.js';

export function registerUser(payload) {
  return apiRequest('/auth/register', { method: 'POST', body: JSON.stringify(payload) });
}

export function loginUser(payload) {
  return apiRequest('/auth/login', { method: 'POST', body: JSON.stringify(payload) });
}

export function sendForgotPasswordOtp(email) {
  return apiRequest('/auth/forgot-password', { method: 'POST', body: JSON.stringify({ email }) });
}

export function verifyOtp(payload) {
  return apiRequest('/auth/verify-otp', { method: 'POST', body: JSON.stringify(payload) });
}

export function resetPassword(payload) {
  return apiRequest('/auth/reset-password', { method: 'POST', body: JSON.stringify(payload) });
}
