import { createContext, useContext, useMemo, useState } from 'react';
import { clearAuth, getStoredUser, login as apiLogin, register as apiRegister, setAuth } from '../api/atmClient';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(getStoredUser);

  const value = useMemo(() => ({
    user,
    isAuthenticated: !!user,
    isAdmin: user?.role === 'ADMIN',
    async login(username, password) {
      const res = await apiLogin(username, password);
      const u = { username: res.username, role: res.role, userId: res.userId };
      setAuth(res.token, u);
      setUser(u);
      return res;
    },
    async register(username, email, password) {
      const res = await apiRegister(username, email, password);
      const u = { username: res.username, role: res.role, userId: res.userId };
      setAuth(res.token, u);
      setUser(u);
      return res;
    },
    logout() {
      clearAuth();
      setUser(null);
    },
  }), [user]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
