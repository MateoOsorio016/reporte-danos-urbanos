import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, expect, it, vi } from 'vitest';
import { App } from '../App';
import { ReportDetail } from '../components/ReportDetail';
import { mapReport } from '../api/mapReport';
import { SAMPLE_CATEGORIAS, SAMPLE_REPORTS } from '../api/sampleReports';

const json = (body: unknown, status = 200) =>
  ({ ok: status < 400, status, json: async () => body }) as Response;

const usuario = { id: 1, username: 'admin', email: 'a@a.co', rol: 'ADMINISTRADOR' };

/** Simula la API: login, categorías y reportes (estos dos exigen token). */
function fakeApi() {
  return vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
    const url = String(input);
    if (url.endsWith('/auth/login/')) {
      const { password } = JSON.parse(String(init?.body));
      return password === 'clave'
        ? json({ access: 'ACCESS', refresh: 'REFRESH', usuario })
        : json({ detail: 'Usuario, correo o contraseña incorrectos.' }, 401);
    }
    const auth = new Headers(init?.headers).get('Authorization');
    if (auth !== 'Bearer ACCESS') return json({ detail: 'No autenticado' }, 401);
    if (url.includes('/categorias/')) return json(SAMPLE_CATEGORIAS);
    if (url.includes('/reportes/')) return json({ count: 4, total_paginas: 1, pagina: 1, results: SAMPLE_REPORTS });
    return json({}, 404);
  });
}

beforeEach(() => {
  localStorage.clear();
  vi.stubGlobal('fetch', fakeApi());
});
afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

async function loginAs(password: string) {
  render(<App />);
  fireEvent.change(screen.getByTestId('login-username'), { target: { value: 'admin' } });
  fireEvent.change(screen.getByTestId('login-password'), { target: { value: password } });
  fireEvent.click(screen.getByTestId('login-submit'));
}

it('muestra el error del login con credenciales incorrectas', async () => {
  await loginAs('mala');
  expect((await screen.findByRole('alert')).textContent).toContain('incorrectos');
});

it('inicia sesión, guarda el token, filtra y cierra sesión', async () => {
  await loginAs('clave');
  expect((await screen.findByTestId('count')).textContent).toBe('Reportes: 4');
  expect(localStorage.getItem('reporte-danos.session')).toContain('ACCESS');

  // las categorías vienen de la API
  await waitFor(() => expect(screen.getAllByRole('option', { name: 'Basura' })).toHaveLength(1));
  fireEvent.change(screen.getByTestId('filter-category'), { target: { value: '1' } });
  expect(screen.getByTestId('count').textContent).toBe('Reportes: 2');

  fireEvent.click(screen.getByTestId('report-item-1'));
  expect(screen.getByTestId('report-detail').textContent).toContain('Dirección de ejemplo 1');
  fireEvent.click(screen.getByTestId('close-detail'));

  fireEvent.change(screen.getByTestId('filter-status'), { target: { value: 'EN_REVISION' } });
  expect(screen.getByText('No hay reportes con esos filtros.')).toBeTruthy();

  fireEvent.click(screen.getByTestId('logout'));
  expect(screen.getByTestId('login-submit')).toBeTruthy();
  expect(localStorage.getItem('reporte-danos.session')).toBeNull();
});

it('muestra la foto cuando existe', () => {
  const report = { ...mapReport(SAMPLE_REPORTS[0]), photoUrl: 'http://api/foto.jpg' };
  render(<ReportDetail report={report} categoryName="Hueco" onClose={vi.fn()} />);
  expect(screen.getByRole('img').getAttribute('src')).toBe('http://api/foto.jpg');
});
