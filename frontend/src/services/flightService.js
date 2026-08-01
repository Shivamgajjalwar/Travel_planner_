import { apiRequest } from '../api/client.js';

// Kept separate from the UI so flight cards can continue using mock data until UI integration.
export async function searchFlights(payload) {
  const response = await apiRequest('/flights/search', {
    method: 'POST',
    body: JSON.stringify(payload),
    skipAuth: true,
  });
  return {
    flights: response?.data ?? [],
    providerMessage: response?.providerMessage ?? null,
  };
}
