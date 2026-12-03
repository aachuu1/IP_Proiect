import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api, setUnauthorizedHandler, tokenStore } from './api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(Boolean(tokenStore.get()));

  const logout = useCallback(() => {
    tokenStore.clear();
    setUser(null);
  }, []);

  const refresh = useCallback(async () => {
    if (!tokenStore.get()) return null;
    const me = await api.get('/auth/me');
    setUser(me);
    return me;
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(logout);
    if (tokenStore.get()) {
      refresh().catch(logout).finally(() => setLoading(false));
    }
  }, [logout, refresh]);

  const acceptAuth = useCallback((res) => {
    tokenStore.set(res.token);
    setUser(res.user);
    return res.user;
  }, []);

  const value = useMemo(() => ({
    user,
    loading,
    login: async (email, password) => acceptAuth(await api.post('/auth/login', { email, password })),
    register: async (payload) => acceptAuth(await api.post('/auth/register', payload)),
    logout,
    refresh,
  }), [user, loading, acceptAuth, logout, refresh]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}

export function homeFor(user) {
  if (!user) return '/login';
  if (user.role === 'ADMIN') return '/admin';
  if (user.role === 'ORGANIZATOR') return '/org';
  return '/';
}
