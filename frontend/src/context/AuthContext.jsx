import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { getUserProfile } from '../api/user.js';

export const AuthContext = createContext(null);

const TOKEN_KEY = 'travelPlannerToken';
const USER_KEY = 'travelPlannerUser';

function getAuthStorage() {
  return localStorage.getItem(TOKEN_KEY) ? localStorage : sessionStorage;
}

function readStoredAuth() {
  const storage = getAuthStorage();
  const token = storage.getItem(TOKEN_KEY);
  const rawUser = storage.getItem(USER_KEY);
  if (!token) return { token: null, user: null };
  try {
    return { token, user: rawUser ? JSON.parse(rawUser) : null };
  } catch {
    storage.removeItem(USER_KEY);
    return { token, user: null };
  }
}

export const AuthProvider = ({ children }) => {
  const [auth, setAuth] = useState(readStoredAuth);

  const clearAuth = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    sessionStorage.removeItem(TOKEN_KEY);
    sessionStorage.removeItem(USER_KEY);
    setAuth({ token: null, user: null });
  }, []);

  useEffect(() => {
    window.addEventListener('travel-planner-auth-expired', clearAuth);
    return () => window.removeEventListener('travel-planner-auth-expired', clearAuth);
  }, []);

  const persistUser = useCallback((user) => {
    const storage = getAuthStorage();
    storage.setItem(USER_KEY, JSON.stringify(user || null));
    setAuth((current) => ({ ...current, user: user || null }));
  }, []);

  const login = useCallback(({ token, user, rememberMe = true }) => {
    clearAuth();
    const storage = rememberMe ? localStorage : sessionStorage;
    storage.setItem(TOKEN_KEY, token);
    storage.setItem(USER_KEY, JSON.stringify(user || null));
    setAuth({ token, user: user || null });
  }, [clearAuth]);

  const refreshProfile = useCallback(async () => {
    if (!auth.token) return null;
    const profile = await getUserProfile();
    persistUser(profile);
    return profile;
  }, [auth.token, persistUser]);

  const value = useMemo(() => ({
    user: auth.user,
    token: auth.token,
    isAuthenticated: Boolean(auth.token),
    login,
    logout: clearAuth,
    refreshProfile,
    updateCurrentUser: persistUser,
  }), [auth, clearAuth, login, persistUser, refreshProfile]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used inside AuthProvider.');
  return context;
}
