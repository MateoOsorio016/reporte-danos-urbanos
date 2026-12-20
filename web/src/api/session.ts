/** Guarda la sesión (tokens JWT y usuario) en localStorage para no perderla al recargar. */

export interface Usuario {
  id: number;
  username: string;
  email: string;
  first_name?: string;
  last_name?: string;
  telefono?: string;
  rol: string;
}

export interface Session {
  access: string;
  refresh: string;
  usuario: Usuario;
}

const KEY = 'reporte-danos.session';

export function getSession(): Session | null {
  try {
    const raw = localStorage.getItem(KEY);
    return raw ? (JSON.parse(raw) as Session) : null;
  } catch {
    return null;
  }
}

export function saveSession(session: Session): void {
  try {
    localStorage.setItem(KEY, JSON.stringify(session));
  } catch {
    /* almacenamiento no disponible: la sesión dura solo mientras la página esté abierta */
  }
}

export function clearSession(): void {
  try {
    localStorage.removeItem(KEY);
  } catch {
    /* nada que limpiar */
  }
}
