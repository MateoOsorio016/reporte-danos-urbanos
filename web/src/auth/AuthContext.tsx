import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { login as apiLogin, logout as apiLogout, setSessionExpiredHandler } from '../api/client';
import { getSession, type Usuario } from '../api/session';

interface AuthValue {
  usuario: Usuario | null;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
  /** Mensaje cuando la sesión se cerró sola (token vencido). */
  aviso: string | null;
}

const AuthContext = createContext<AuthValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<Usuario | null>(() => getSession()?.usuario ?? null);
  const [aviso, setAviso] = useState<string | null>(null);

  useEffect(() => {
    setSessionExpiredHandler(() => {
      setUsuario(null);
      setAviso('Tu sesión expiró. Inicia sesión de nuevo.');
    });
    return () => setSessionExpiredHandler(() => {});
  }, []);

  const login = useCallback(async (username: string, password: string) => {
    const session = await apiLogin(username, password);
    setAviso(null);
    setUsuario(session.usuario);
  }, []);

  const logout = useCallback(() => {
    apiLogout();
    setAviso(null);
    setUsuario(null);
  }, []);

  const value = useMemo(() => ({ usuario, login, logout, aviso }), [usuario, login, logout, aviso]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthValue {
  const value = useContext(AuthContext);
  if (!value) throw new Error('useAuth debe usarse dentro de <AuthProvider>');
  return value;
}
