import { afterEach, describe, expect, it, vi } from 'vitest';
import { login } from '../api/client';
import { getSession, saveSession, validarSesion } from '../api/session';

const usuario = { id: 3, username: 'ana', email: 'ana@correo.co', rol: 'CIUDADANO' };
const respuesta = (body: unknown) => new Response(JSON.stringify(body), { status: 200 });

afterEach(() => {
  localStorage.clear();
  vi.unstubAllGlobals();
});

describe('validación de la sesión', () => {
  it('conserva solo los campos conocidos del usuario', () => {
    const sesion = validarSesion({
      access: 'a.b.c',
      refresh: 'd.e.f',
      usuario: { ...usuario, telefono: '3001234567', es_superusuario: true },
      extra: '<script>',
    });
    expect(sesion).toEqual({ access: 'a.b.c', refresh: 'd.e.f', usuario: { ...usuario, telefono: '3001234567' } });
  });

  it('rechaza tokens con caracteres no permitidos', () => {
    expect(() => validarSesion({ access: '<img onerror=x>', refresh: 'r', usuario })).toThrow('no es válida');
  });

  it('rechaza un rol desconocido', () => {
    expect(() => validarSesion({ access: 'a', refresh: 'r', usuario: { ...usuario, rol: 'ROOT' } })).toThrow();
  });

  it('rechaza un usuario sin id numérico', () => {
    expect(() => validarSesion({ access: 'a', refresh: 'r', usuario: { ...usuario, id: '1' } })).toThrow();
  });

  it('ignora una sesión alterada en el navegador', () => {
    localStorage.setItem('reporte-danos.session', JSON.stringify({ access: 'a', refresh: 'r', usuario: { rol: 'ADMINISTRADOR' } }));
    expect(getSession()).toBeNull();
  });

  it('no guarda la sesión si la respuesta del login no es válida', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(respuesta({ access: 'a', refresh: 'r', usuario: { ...usuario, rol: 'ROOT' } })));
    await expect(login('ana', 'clave')).rejects.toThrow('no es válida');
    expect(getSession()).toBeNull();
  });

  it('guarda una sesión válida', () => {
    saveSession({ access: 'a', refresh: 'r', usuario });
    expect(getSession()?.usuario.username).toBe('ana');
  });
});
