import { searchDestinations } from '../api/trips.js';

// Keep every entry point on the same Geoapify-backed destination contract.
export async function resolveDestination(query) {
  const response = await searchDestinations(query.trim());
  const cities = response?.cities || [];
  const normalizedQuery = query.trim().toLowerCase();
  const selected = cities.find((city) => city.city?.trim().toLowerCase() === normalizedQuery) || cities[0];

  if (selected?.latitude == null || selected?.longitude == null) {
    throw new Error('Location coordinates are unavailable. Please choose a more specific destination.');
  }

  return {
    city: selected.city || query.trim(),
    state: selected.state || null,
    country: selected.country || null,
    formattedAddress: selected.formattedAddress || [selected.city || query.trim(), selected.state, selected.country].filter(Boolean).join(', '),
    latitude: selected.latitude,
    longitude: selected.longitude,
    placeId: selected.placeId || null,
    timezone: selected.timezone || null,
  };
}
