import { STATUSES, type Report, type Status } from '../domain/report';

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

export function mapReport(dto: ReportDto): Report {
  return {
    id: dto.id,
    categoryId: dto.categoria,
    categoryName: dto.categoria_nombre || `Categoría ${dto.categoria}`,
    status: dto.estado in STATUSES ? (dto.estado as Status) : 'PENDIENTE',
    description: dto.descripcion,
    address: dto.direccion || 'Dirección no disponible',
    // DRF serializa DecimalField como texto, por eso se convierte.
    latitude: Number(dto.latitud),
    longitude: Number(dto.longitud),
    photoUrl: dto.foto,
    createdAt: dto.fecha_creacion,
  };
}
