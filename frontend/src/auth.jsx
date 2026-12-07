import { createContext, useContext, useEffect, useState } from 'react';
import { api, getToken, removeToken, saveToken } from './api.js';

const AuthContext = createContext(null);

// tine minte utilizatorul logat si il face disponibil in toate paginile
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  async function refresh() {
    const me = await api.get('/auth/me');
    setUser(me);
  }

  // la pornire, daca avem token salvat, cerem datele utilizatorului
  useEffect(() => {
    if (!getToken()) {
      setLoading(false);
      return;
    }
    refresh()
      .catch(() => removeToken())
      .finally(() => setLoading(false));
  }, []);

  async function login(email, password) {
    const res = await api.post('/auth/login', { email, password });
    saveToken(res.token);
    setUser(res.user);
    return res.user;
  }

  async function register(data) {
    const res = await api.post('/auth/register', data);
    saveToken(res.token);
    setUser(res.user);
    return res.user;
  }

  function logout() {
    removeToken();
    setUser(null);
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, refresh }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}

// pagina principala in functie de rol
export function homeFor(user) {
  if (user.role === 'ADMIN') return '/admin';
  if (user.role === 'ORGANIZATOR') return '/org';
  return '/';
}
