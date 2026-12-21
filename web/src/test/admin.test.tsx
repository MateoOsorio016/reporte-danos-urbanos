import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { cambiarEstado, cambiarPrioridad, fetchEstadisticas } from '../api/adminApi';
import { SAMPLE_CATEGORIAS, SAMPLE_REPORTS } from '../api/sampleReports';
import { saveSession } from '../api/session';
import { App } from '../App';

const json = (body: unknown, status = 200) =>
  ({ ok: status < 400, status, json: async () => body }) as Response;

const admin = { id: 9, username: 'admin', email: 'a@a.co', rol: 'ADMINISTRADOR' };
const ciudadano = { id: 2, username: 'ana', email: 'c@c.co', rol: 'CIUDADANO' };

const STATS = {
  total: 4,
  por_estado: { PENDIENTE: 1, EN_REVISION: 1, EN_PROCESO: 1, RESUELTO: 1 },
  por_categoria: { 'Hueco en la vía': 2, 'Alumbrado público': 1, Basura: 1 },
  horas_promedio_resolucion: 36.5,
};

/** API simulada con estado: el PATCH cambia el reporte y agrega un seguimiento. */
function fakeApi() {
  const reports = SAMPLE_REPORTS.map((r) => ({ ...r, prioridad: 'MEDIA', seguimientos: [] as unknown[] }));
  return vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
    const url = String(input);
    const method = init?.method ?? 'GET';
    const body = init?.body ? JSON.parse(String(init.body)) : {};
    if (url.endsWith('/categorias/')) return json(SAMPLE_CATEGORIAS);
    if (url.endsWith('/reportes/estadisticas/')) return json(STATS);
    const detail = url.match(/\/reportes\/(\d+)\/(estado\/|prioridad\/)?$/);
    if (detail) {
      const report = reports.find((r) => r.id === Number(detail[1]))!;
      if (method === 'PATCH' && detail[2] === 'estado/') {
        if (body.estado === 'RESUELTO' && report.estado === 'PENDIENTE') {
          return json({ detail: 'No se puede pasar de PENDIENTE a RESUELTO.' }, 400);
        }
        report.seguimientos.push({
          estado_anterior: report.estado, estado_nuevo: body.estado, comentario: body.comentario,
          usuario: 'admin', fecha_seguimiento: '2026-12-20T10:00:00-05:00',
        });
        report.estado = body.estado;
      }
      if (method === 'PATCH' && detail[2] === 'prioridad/') report.prioridad = body.prioridad;
      return json(report);
    }
    if (url.includes('/reportes/')) return json({ count: 4, total_paginas: 1, pagina: 1, results: reports });
    return json({}, 404);
  });
}

let api: ReturnType<typeof fakeApi>;
beforeEach(() => {
  localStorage.clear();
  api = fakeApi();
  vi.stubGlobal('fetch', api);
});
afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

describe('adminApi', () => {
  beforeEach(() => saveSession({ access: 'A', refresh: 'R', usuario: admin }));

  it('envía estado y comentario con PATCH', async () => {
    const detail = await cambiarEstado(1, 'EN_REVISION', 'Se envía cuadrilla');
    const [url, init] = api.mock.calls[0];
    expect(String(url)).toMatch(/\/reportes\/1\/estado\/$/);
    expect(init?.method).toBe('PATCH');
    expect(JSON.parse(String(init?.body))).toEqual({ estado: 'EN_REVISION', comentario: 'Se envía cuadrilla' });
    expect(new Headers(init?.headers).get('Authorization')).toBe('Bearer A');
    expect(detail.status).toBe('EN_REVISION');
    expect(detail.history[0]).toMatchObject({ from: 'PENDIENTE', to: 'EN_REVISION', comment: 'Se envía cuadrilla' });
  });

  it('muestra el mensaje de la API si la transición no es válida', async () => {
    await expect(cambiarEstado(1, 'RESUELTO', 'x')).rejects.toThrow('No se puede pasar de PENDIENTE a RESUELTO');
  });

  it('cambia la prioridad', async () => {
    expect((await cambiarPrioridad(2, 'ALTA')).priority).toBe('ALTA');
    expect(JSON.parse(String(api.mock.calls[0][1]?.body))).toEqual({ prioridad: 'ALTA' });
  });

  it('lee las estadísticas', async () => {
    expect(await fetchEstadisticas()).toEqual(STATS);
  });
});

describe('pantallas del administrador', () => {
  it('cambia estado con comentario, cambia prioridad y actualiza el historial', async () => {
    saveSession({ access: 'A', refresh: 'R', usuario: admin });
    render(<App />);
    fireEvent.click(await screen.findByTestId('report-item-1'));

    expect(await screen.findByText('Sin cambios de estado todavía.')).toBeTruthy();
    const save = screen.getByTestId('save-status') as HTMLButtonElement;
    expect(save.disabled).toBe(true); // sin comentario no se puede guardar

    fireEvent.change(screen.getByTestId('new-status'), { target: { value: 'EN_REVISION' } });
    fireEvent.change(screen.getByTestId('status-comment'), { target: { value: 'Se envía cuadrilla' } });
    fireEvent.click(screen.getByTestId('save-status'));

    expect((await screen.findByRole('status')).textContent).toContain('En revisión');
    expect(screen.getByTestId('detail-status').textContent).toBe('En revisión');
    expect(screen.getByTestId('history').textContent).toContain('Se envía cuadrilla');
    // el siguiente estado posible ahora es "En proceso"
    expect((screen.getByTestId('new-status') as HTMLSelectElement).value).toBe('EN_PROCESO');

    fireEvent.change(screen.getByTestId('new-priority'), { target: { value: 'ALTA' } });
    fireEvent.click(screen.getByTestId('save-priority'));
    await waitFor(() => expect(screen.getByTestId('detail-priority').textContent).toBe('Prioridad alta'));
  });

  it('muestra las estadísticas', async () => {
    saveSession({ access: 'A', refresh: 'R', usuario: admin });
    render(<App />);
    fireEvent.click(await screen.findByTestId('tab-estadisticas'));
    expect((await screen.findByTestId('stats-total')).textContent).toBe('4');
    expect(screen.getByTestId('stats-hours').textContent).toBe('36.5');
    expect(screen.getByTestId('stats').textContent).toContain('Hueco en la vía');
  });

  it('el ciudadano no ve acciones ni estadísticas', async () => {
    saveSession({ access: 'A', refresh: 'R', usuario: ciudadano });
    render(<App />);
    fireEvent.click(await screen.findByTestId('report-item-1'));
    await screen.findByTestId('report-detail');
    expect(screen.queryByTestId('save-status')).toBeNull();
    expect(screen.queryByTestId('tab-estadisticas')).toBeNull();
  });
});
