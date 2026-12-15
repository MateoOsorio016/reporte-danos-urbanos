import { afterEach, describe, expect, it, vi } from 'vitest';
import { mapReport, type ReportDto } from '../api/mapReport';
import { fetchReports } from '../api/reportsApi';
import { SAMPLE_REPORTS } from '../api/sampleReports';
import { filterReports } from '../domain/report';

const reports = SAMPLE_REPORTS.map(mapReport);
const respond = (body: unknown, ok = true) =>
  ({ ok, status: ok ? 200 : 500, json: async () => body }) as Response;

afterEach(() => vi.unstubAllGlobals());

describe('filterReports', () => {
  it('sin filtros devuelve todo', () => {
    expect(filterReports(reports, { category: '', status: '' })).toHaveLength(4);
  });
  it('combina categoría y estado', () => {
    const result = filterReports(reports, { category: 'pothole', status: 'resolved' });
    expect(result.map((r) => r.id)).toEqual([4]);
  });
});

describe('mapReport', () => {
  it('convierte coordenadas y usa valores seguros', () => {
    const dto: ReportDto = { ...SAMPLE_REPORTS[0], category: 'x', status: 'y', address: null, latitude: '4.5' };
    expect(mapReport(dto)).toMatchObject({
      category: 'other', status: 'pending', address: 'Dirección no disponible', latitude: 4.5,
    });
  });
});

describe('fetchReports', () => {
  it('usa datos de ejemplo sin URL', async () => {
    expect(await fetchReports('')).toHaveLength(4);
  });
  it('acepta una lista simple', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(respond(SAMPLE_REPORTS)));
    expect(await fetchReports('http://api/')).toHaveLength(4);
  });
  it('recorre la paginación', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(respond({ results: [SAMPLE_REPORTS[0]], next: 'http://api/reports/?page=2' }))
      .mockResolvedValueOnce(respond({ results: [SAMPLE_REPORTS[1]], next: null }));
    vi.stubGlobal('fetch', fetchMock);
    expect(await fetchReports('http://api')).toHaveLength(2);
    expect(fetchMock).toHaveBeenCalledTimes(2);
  });
  it('falla con respuesta de error', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(respond({}, false)));
    await expect(fetchReports('http://api')).rejects.toThrow('500');
  });
});
