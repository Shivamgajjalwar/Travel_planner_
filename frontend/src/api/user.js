import { apiRequest } from './client.js';

export async function getUserProfile() {
  const response = await apiRequest('/users/profile');
  return response.data;
}

export async function updateUserProfile(payload) {
  const response = await apiRequest('/users/profile', {
    method: 'PUT',
    body: JSON.stringify(payload),
  });
  return response.data;
}

export function changePassword(payload) {
  return apiRequest('/users/change-password', {
    method: 'PUT',
    body: JSON.stringify(payload),
  });
}
