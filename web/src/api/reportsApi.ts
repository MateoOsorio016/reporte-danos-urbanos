import type { Report } from '../domain/report';
import { apiGet } from './client';
import { mapReport, type ReportDto } from './mapReport';

interface Page {
  results: ReportDto[];
  total_paginas?: number;
  pagina?: number;
  next?: string | null;
}

/**
 * GET /reportes/ (requiere token). Recorre todas las páginas.
 * El administrador recibe todos los reportes; el ciudadano solo los suyos.
 */
export async function fetchReports(signal?: AbortSignal): Promise<Report[]> {
  const reports: ReportDto[] = [];
  let page = 1;
  for (;;) {
    const body = await apiGet<ReportDto[] | Page>(`reportes/?page=${page}`, signal);
    if (Array.isArray(body)) return body.map(mapReport);
    reports.push(...body.results);
    const hasMore = body.total_paginas !== undefined ? page < body.total_paginas : Boolean(body.next);
    if (!hasMore || body.results.length === 0) break;
    page += 1;
  }
  return reports.map(mapReport);
}
