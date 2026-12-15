import type { Report } from '../domain/report';
import { mapReport, type ReportDto } from './mapReport';
import { SAMPLE_REPORTS } from './sampleReports';

interface Page {
  results: ReportDto[];
  next: string | null;
}

/** Trae todos los reportes. Acepta respuesta como lista o paginada (DRF). */
export async function fetchReports(
  baseUrl: string = import.meta.env.VITE_API_URL ?? '',
  signal?: AbortSignal,
): Promise<Report[]> {
  if (!baseUrl) return SAMPLE_REPORTS.map(mapReport);

  const reports: ReportDto[] = [];
  let url: string | null = `${baseUrl.replace(/\/$/, '')}/reports/`;
  while (url) {
    const response: Response = await fetch(url, { signal });
    if (!response.ok) throw new Error(`Error ${response.status} al consultar los reportes`);
    const body = (await response.json()) as ReportDto[] | Page;
    if (Array.isArray(body)) return body.map(mapReport);
    reports.push(...body.results);
    url = body.next;
  }
  return reports.map(mapReport);
}
