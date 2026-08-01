import { apiRequest } from './client.js';

export async function searchCabs(payload) {
  const response = await apiRequest('/cabs/search', { method: 'POST', body: JSON.stringify(payload) });
  return { cabs: response?.data || [], message: response?.message, providerMessage: response?.providerMessage };
}
