import { apiRequest, getStoredToken } from './client.js';

const unwrap = (response) => response?.data ?? response;

export async function getMyTrips() {
  return unwrap(await apiRequest('/trips')) || [];
}

export async function getBookableTrips() {
  const eligibleStatuses = new Set(['ACTIVE', 'ONGOING', 'PLANNED', 'DRAFT']);
  const trips = await getMyTrips();
  return trips
    .filter((trip) => eligibleStatuses.has(String(trip.status || '').toUpperCase()) && !trip.deleted)
    .sort((left, right) => {
      const leftDate = new Date(left.createdAt || left.updatedAt || 0).getTime() || 0;
      const rightDate = new Date(right.createdAt || right.updatedAt || 0).getTime() || 0;
      return rightDate - leftDate || Number(right.id || 0) - Number(left.id || 0);
    });
}

export async function getTrip(id) {
  return unwrap(await apiRequest(`/trips/${id}`));
}

export async function createTrip(payload) {
  if (!getStoredToken()) {
    throw new Error('Please log in before creating a trip.');
  }
  return unwrap(await apiRequest('/trips', { method: 'POST', body: JSON.stringify(payload) }));
}

export async function startTrip(payload) { return unwrap(await apiRequest('/trips/start', { method: 'POST', body: JSON.stringify(payload) })); }
export async function updateTransport(id, payload) { return unwrap(await apiRequest(`/trips/${id}/transport`, { method: 'PUT', body: JSON.stringify(payload) })); }
export async function updatePlannedTransport(id, transportTypes) { return unwrap(await apiRequest(`/trips/${id}/planned-transport`, { method: 'PATCH', body: JSON.stringify({ transportTypes }) })); }
export async function updateHotel(id, payload) { return unwrap(await apiRequest(`/trips/${id}/hotel`, { method: 'PUT', body: JSON.stringify(payload) })); }
export async function reviewTrip(id, payload) { return unwrap(await apiRequest(`/trips/${id}/review`, { method: 'PUT', body: JSON.stringify(payload) })); }
export async function confirmTrip(id) { return unwrap(await apiRequest(`/trips/${id}/confirm`, { method: 'POST' })); }

export async function updateTrip(id, payload) {
  return unwrap(await apiRequest(`/trips/${id}`, { method: 'PUT', body: JSON.stringify(payload) }));
}

export async function cancelTrip(id) {
  return unwrap(await apiRequest(`/trips/${id}/cancel`, { method: 'PUT' }));
}

export async function deleteTrip(id) {
  return apiRequest(`/trips/${id}`, { method: 'DELETE' });
}

export async function searchDestinations(query) {
  return apiRequest(`/destinations/search?query=${encodeURIComponent(query)}`);
}

export async function getCurrentWeather(latitude, longitude) {
  const coordinates = `lat=${encodeURIComponent(latitude)}&lon=${encodeURIComponent(longitude)}`;
  return apiRequest(`/weather/current?${coordinates}`);
}

export async function getNearbyAttractions(latitude, longitude) {
  const coordinates = `lat=${encodeURIComponent(latitude)}&lon=${encodeURIComponent(longitude)}`;
  return apiRequest(`/places/nearby?${coordinates}`);
}

export async function getNearbyHotels(latitude, longitude) {
  const coordinates = `lat=${encodeURIComponent(latitude)}&lon=${encodeURIComponent(longitude)}`;
  return apiRequest(`/hotels/nearby?${coordinates}`);
}

export async function getTripPlanningDetails(latitude, longitude) {
  const coordinates = `lat=${encodeURIComponent(latitude)}&lon=${encodeURIComponent(longitude)}`;
  const [weather, attractions, hotels] = await Promise.all([
    apiRequest(`/weather/current?${coordinates}`),
    apiRequest(`/places/nearby?${coordinates}`),
    apiRequest(`/hotels/nearby?${coordinates}`),
  ]);

  return { weather, attractions, hotels };
}
