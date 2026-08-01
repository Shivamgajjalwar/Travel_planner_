import { ApiError } from './errors.js';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

export function getStoredToken() {
  return localStorage.getItem('travelPlannerToken') || sessionStorage.getItem('travelPlannerToken');
}

export async function apiRequest(path, { skipAuth = false, responseType = 'auto', ...options } = {}) {
  const token = skipAuth ? null : getStoredToken();
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });

  const contentType = response.headers.get('content-type') || '';
  const data = responseType === 'blob' && response.ok ? await response.blob()
    : contentType.includes('application/json') ? await response.json() : await response.text();

  // Public integrations can legitimately return 401/403 (for example, an
  // upstream provider rejecting its own API key). Those responses must not
  // erase a valid application session.
  const protectedApplicationEndpoint = ['/trips', '/users', '/budgets', '/expenses', '/recommendations']
    .some((endpoint) => path.startsWith(endpoint));
  if (token && response.status === 401 && protectedApplicationEndpoint) {
    window.dispatchEvent(new Event('travel-planner-auth-expired'));
  }

  if (!response.ok) {
    throw new ApiError(data, response.status);
  }

  return data;
}
