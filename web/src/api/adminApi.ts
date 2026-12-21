import type { Estadisticas, Priority, ReportDetail, Status } from '../domain/report';
import { apiGet, apiSend } from './client';
import { mapReport, mapReportDetail, type ReportDetailDto, type ReportDto } from './mapReport';

/** GET /reportes/{id}/ — detalle con el historial de seguimientos. */
export async function fetchReportDetail(id: number, signal?: AbortSignal): Promise<ReportDetail> {
  return mapReportDetail(await apiGet<ReportDetailDto>(`reportes/${id}/`, signal));
}

/** PATCH /reportes/{id}/estado/ (solo administrador). Devuelve el detalle actualizado. */
export async function cambiarEstado(id: number, estado: Status, comentario: string): Promise<ReportDetail> {
  const body = await apiSend<ReportDetailDto>(`reportes/${id}/estado/`, 'PATCH', { estado, comentario });
  return mapReportDetail(body);
}

/** PATCH /reportes/{id}/prioridad/ (solo administrador). */
export async function cambiarPrioridad(id: number, prioridad: Priority) {
  return mapReport(await apiSend<ReportDto>(`reportes/${id}/prioridad/`, 'PATCH', { prioridad }));
}

/** GET /reportes/estadisticas/ (solo administrador). */
export async function fetchEstadisticas(signal?: AbortSignal): Promise<Estadisticas> {
  const body = await apiGet<Partial<Estadisticas>>('reportes/estadisticas/', signal);
  return {
    total: body.total ?? 0,
    por_estado: body.por_estado ?? {},
    por_categoria: body.por_categoria ?? {},
    horas_promedio_resolucion: body.horas_promedio_resolucion ?? null,
  };
}
