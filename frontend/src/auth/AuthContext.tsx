import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { authApi } from '../api/authApi';
import { onUnauthorized } from '../api/http';
import type { AuthResponse, Credentials } from '../api/types';
import { clearSession, loadSession, saveSession } from './tokenStorage';

interface AuthState {
  session: AuthResponse | null;
  isAdmin: boolean;
  login: (credentials: Credentials) => Promise<void>;
  register: (credentials: Credentials) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<AuthResponse | null>(loadSession);

  const startSession = useCallback((response: AuthResponse) => {
    saveSession(response);
    setSession(response);
  }, []);

  const logout = useCallback(() => {
    clearSession();
    setSession(null);
  }, []);

  useEffect(() => onUnauthorized(logout), [logout]);

  const value = useMemo<AuthState>(
    () => ({
      session,
      isAdmin: session?.role === 'ADMIN',
      login: async (credentials) => startSession(await authApi.login(credentials)),
      register: async (credentials) => startSession(await authApi.register(credentials)),
      logout,
    }),
    [session, startSession, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthState {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return context;
}
