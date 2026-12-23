import { API_URL } from './config';
import { clearSession, esToken, getSession, saveSession, validarSesion, type Session } from './session';

/** Error que indica que la sesión ya no es válida y hay que volver a iniciar sesión. */
export class SessionExpiredError extends Error {
  constructor() {
    super('La sesión expiró. Inicia sesión de nuevo.');
    this.name = 'SessionExpiredError';
  }
}

let onSessionExpired: () => void = () => {};

/** Permite a la app reaccionar (mostrar el login) cuando el token ya no sirve. */
export function setSessionExpiredHandler(handler: () => void): void {
  onSessionExpired = handler;
}

const url = (path: string) => (/^https?:\/\//.test(path) ? path : `${API_URL}/${path.replace(/^\//, '')}`);

async function readError(response: Response, fallback: string): Promise<string> {
  try {
    const body = await response.json();
    if (body?.detail) return String(body.detail);
    const first = Object.values(body ?? {})[0];
    if (Array.isArray(first) && first.length) return String(first[0]);
  } catch {
    /* respuesta sin JSON */
  }
  return fallback;
}

/** POST /auth/login/ — "username" puede ser el usuario o el correo. Devuelve y guarda el token. */
export async function login(username: string, password: string): Promise<Session> {
  const response = await fetch(url('auth/login/'), {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password }),
  });
  if (!response.ok) {
    throw new Error(await readError(response, `Error ${response.status} al iniciar sesión`));
  }
  const session = validarSesion(await response.json());
  saveSession(session);
  return session;
}

export function logout(): void {
  clearSession();
}

/** POST /auth/refresh/ — renueva el access token con el refresh token. */
async function refreshAccess(): Promise<string | null> {
  const session = getSession();
  if (!session?.refresh) return null;
  const response = await fetch(url('auth/refresh/'), {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ refresh: session.refresh }),
  });
  if (!response.ok) return null;
  const body = (await response.json()) as { access?: unknown; refresh?: unknown };
  if (!esToken(body?.access)) return null;
  const refresh = esToken(body.refresh) ? body.refresh : session.refresh;
  saveSession({ ...session, access: body.access, refresh });
  return body.access;
}

function expire(): never {
  clearSession();
  onSessionExpired();
  throw new SessionExpiredError();
}

/**
 * Petición autenticada: agrega "Authorization: Bearer <access>".
 * Si la API responde 401, intenta renovar el token una vez y repite la petición.
 */
export async function apiFetch(path: string, init: RequestInit = {}): Promise<Response> {
  const send = (token: string) => {
    const headers = new Headers(init.headers);
    headers.set('Authorization', `Bearer ${token}`);
    return fetch(url(path), { ...init, headers });
  };

  const token = getSession()?.access;
  if (!token) expire();

  let response = await send(token);
  if (response.status === 401) {
    const renewed = await refreshAccess();
    if (!renewed) expire();
    response = await send(renewed);
    if (response.status === 401) expire();
  }
  return response;
}

/** GET autenticado que devuelve el JSON o lanza un error legible. */
export async function apiGet<T>(path: string, signal?: AbortSignal): Promise<T> {
  const response = await apiFetch(path, { signal });
  if (!response.ok) throw new Error(await readError(response, `Error ${response.status} al consultar ${path}`));
  return (await response.json()) as T;
}

/** PATCH / POST / PUT autenticado con cuerpo JSON. Devuelve el JSON o lanza el mensaje de la API. */
export async function apiSend<T>(path: string, method: 'POST' | 'PATCH' | 'PUT', body: unknown): Promise<T> {
  const response = await apiFetch(path, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  if (!response.ok) throw new Error(await readError(response, `Error ${response.status} en ${path}`));
  return (await response.json()) as T;
}
