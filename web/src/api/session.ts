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
const TOKEN = /^[\w.-]{1,4096}$/;
const ROLES = ['CIUDADANO', 'ADMINISTRADOR'];

export class RespuestaInvalidaError extends Error {
  constructor() {
    super('La respuesta del servidor no es válida.');
    this.name = 'RespuestaInvalidaError';
  }
}

const esTexto = (valor: unknown, maximo = 254): valor is string => typeof valor === 'string' && valor.length <= maximo;

function textoOpcional(valor: unknown): string | undefined {
  if (valor === undefined || valor === null) return undefined;
  if (!esTexto(valor)) throw new RespuestaInvalidaError();
  return valor;
}

export function esToken(valor: unknown): valor is string {
  return typeof valor === 'string' && TOKEN.test(valor);
}

export function validarUsuario(valor: unknown): Usuario {
  if (!valor || typeof valor !== 'object') throw new RespuestaInvalidaError();
  const datos = valor as Record<string, unknown>;
  const { id, username, email, rol } = datos;
  if (typeof id !== 'number' || !Number.isInteger(id) || !esTexto(username, 150) || !esTexto(email)) {
    throw new RespuestaInvalidaError();
  }
  if (typeof rol !== 'string' || !ROLES.includes(rol)) throw new RespuestaInvalidaError();
  const usuario: Usuario = { id, username, email, rol };
  const opcionales = {
    first_name: textoOpcional(datos.first_name),
    last_name: textoOpcional(datos.last_name),
    telefono: textoOpcional(datos.telefono),
  };
  for (const [campo, texto] of Object.entries(opcionales)) {
    if (texto !== undefined) usuario[campo as keyof typeof opcionales] = texto;
  }
  return usuario;
}

export function validarSesion(valor: unknown): Session {
  if (!valor || typeof valor !== 'object') throw new RespuestaInvalidaError();
  const { access, refresh, usuario } = valor as Record<string, unknown>;
  if (!esToken(access) || !esToken(refresh)) throw new RespuestaInvalidaError();
  return { access, refresh, usuario: validarUsuario(usuario) };
}

export function getSession(): Session | null {
  try {
    const raw = localStorage.getItem(KEY);
    return raw ? validarSesion(JSON.parse(raw)) : null;
  } catch {
    return null;
  }
}

export function saveSession(session: Session): void {
  try {
    localStorage.setItem(KEY, JSON.stringify(validarSesion(session)));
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
