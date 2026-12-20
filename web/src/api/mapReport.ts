import { PRIORITIES, STATUSES, type Priority, type Report, type ReportDetail, type Status } from '../domain/report';

/** Reporte tal como lo devuelve la API (ver docs/API.md). Si la API cambia, solo se toca este archivo. */
export interface ReportDto {
  id: number;
  ciudadano?: string;
  categoria: number;
  categoria_nombre?: string;
  estado: string;
  estado_display?: string;
  descripcion: string;
  prioridad?: string;
  foto: string | null;
  latitud: number | string;
  longitud: number | string;
  direccion: string | null;
  fecha_creacion: string;
}

export interface SeguimientoDto {
  id?: number;
  estado_anterior: string;
  estado_nuevo: string;
  comentario: string;
  usuario: string;
  fecha_seguimiento?: string;
  fecha?: string;
}

export interface ReportDetailDto extends ReportDto {
  seguimientos?: SeguimientoDto[];
}

const toStatus = (value: string): Status => (value in STATUSES ? (value as Status) : 'PENDIENTE');

export function mapReport(dto: ReportDto): Report {
  return {
    id: dto.id,
    categoryId: dto.categoria,
    categoryName: dto.categoria_nombre || `Categoría ${dto.categoria}`,
    status: toStatus(dto.estado),
    priority: dto.prioridad && dto.prioridad in PRIORITIES ? (dto.prioridad as Priority) : 'MEDIA',
    citizen: dto.ciudadano ?? '',
    description: dto.descripcion,
    address: dto.direccion || 'Dirección no disponible',
    // DRF serializa DecimalField como texto, por eso se convierte.
    latitude: Number(dto.latitud),
    longitude: Number(dto.longitud),
    photoUrl: dto.foto,
    createdAt: dto.fecha_creacion,
  };
}

export function mapReportDetail(dto: ReportDetailDto): ReportDetail {
  return {
    ...mapReport(dto),
    history: (dto.seguimientos ?? []).map((s) => ({
      from: toStatus(s.estado_anterior),
      to: toStatus(s.estado_nuevo),
      comment: s.comentario,
      user: s.usuario,
      date: s.fecha_seguimiento ?? s.fecha ?? '',
    })),
  };
}
