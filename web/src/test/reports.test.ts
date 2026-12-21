import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { fetchCategorias } from '../api/categoriasApi';
import { apiGet, login, SessionExpiredError } from '../api/client';
import { mapReport, type ReportDto } from '../api/mapReport';
import { fetchReports } from '../api/reportsApi';
import { SAMPLE_CATEGORIAS, SAMPLE_REPORTS } from '../api/sampleReports';
import { getSession, saveSession } from '../api/session';
import { filterReports } from '../domain/report';

const reports = SAMPLE_REPORTS.map(mapReport);
const respond = (body: unknown, status = 200) =>
  ({ ok: status < 400, status, json: async () => body }) as Response;
const usuario = { id: 1, username: 'u', email: 'u@u.co', rol: 'CIUDADANO' };
const authOf = (call: unknown[]) => new Headers((call[1] as RequestInit)?.headers).get('Authorization');

beforeEach(() => {
  localStorage.clear();
  saveSession({ access: 'A1', refresh: 'R1', usuario });
});
afterEach(() => vi.unstubAllGlobals());

describe('filterReports', () => {
  it('sin filtros devuelve todo', () => {
    expect(filterReports(reports, { category: '', status: '' })).toHaveLength(4);
  });
  it('combina categoría y estado', () => {
    const result = filterReports(reports, { category: '1', status: 'RESUELTO' });
    expect(result.map((r) => r.id)).toEqual([4]);
  });
});

describe('mapReport', () => {
  it('convierte coordenadas y usa valores seguros', () => {
    const dto: ReportDto = { ...SAMPLE_REPORTS[0], estado: 'y', direccion: null, latitud: '4.5' };
    expect(mapReport(dto)).toMatchObject({
      status: 'PENDIENTE', address: 'Dirección no disponible', latitude: 4.5, categoryId: 1,
    });
  });
});

describe('login', () => {
  it('guarda el token devuelto', async () => {
    localStorage.clear();
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(respond({ access: 'X', refresh: 'Y', usuario })));
    await login('u', 'p');
    expect(getSession()?.access).toBe('X');
  });
  it('lanza el mensaje de la API', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(respond({ detail: 'Credenciales malas' }, 401)));
    await expect(login('u', 'p')).rejects.toThrow('Credenciales malas');
  });
});

describe('peticiones con token', () => {
  it('envía el Bearer token a /categorias/', async () => {
    const fetchMock = vi.fn().mockResolvedValue(respond(SAMPLE_CATEGORIAS));
    vi.stubGlobal('fetch', fetchMock);
    expect(await fetchCategorias()).toHaveLength(3);
    expect(String(fetchMock.mock.calls[0][0])).toMatch(/\/api\/categorias\/$/);
    expect(authOf(fetchMock.mock.calls[0])).toBe('Bearer A1');
  });

  it('renueva el token con refresh cuando recibe 401', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(respond({}, 401))
      .mockResolvedValueOnce(respond({ access: 'A2' }))
      .mockResolvedValueOnce(respond(SAMPLE_CATEGORIAS));
    vi.stubGlobal('fetch', fetchMock);
    expect(await fetchCategorias()).toHaveLength(3);
    expect(String(fetchMock.mock.calls[1][0])).toMatch(/\/auth\/refresh\/$/);
    expect(authOf(fetchMock.mock.calls[2])).toBe('Bearer A2');
    expect(getSession()?.access).toBe('A2');
  });

  it('cierra la sesión si el refresh también falla', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(respond({}, 401)));
    await expect(apiGet('categorias/')).rejects.toBeInstanceOf(SessionExpiredError);
    expect(getSession()).toBeNull();
  });

  it('sin sesión no hace la petición', async () => {
    localStorage.clear();
    const fetchMock = vi.fn();
    vi.stubGlobal('fetch', fetchMock);
    await expect(apiGet('categorias/')).rejects.toBeInstanceOf(SessionExpiredError);
    expect(fetchMock).not.toHaveBeenCalled();
  });
});

describe('fetchReports', () => {
  it('acepta una lista simple', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(respond(SAMPLE_REPORTS)));
    expect(await fetchReports()).toHaveLength(4);
  });
  it('recorre la paginación de la API', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(respond({ count: 2, total_paginas: 2, pagina: 1, results: [SAMPLE_REPORTS[0]] }))
      .mockResolvedValueOnce(respond({ count: 2, total_paginas: 2, pagina: 2, results: [SAMPLE_REPORTS[1]] }));
    vi.stubGlobal('fetch', fetchMock);
    expect(await fetchReports()).toHaveLength(2);
    expect(String(fetchMock.mock.calls[1][0])).toContain('page=2');
  });
  it('falla con respuesta de error', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(respond({}, 500)));
    await expect(fetchReports()).rejects.toThrow('500');
  });
});
