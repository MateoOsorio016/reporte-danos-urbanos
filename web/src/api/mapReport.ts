import { CATEGORIES, STATUSES, type Category, type Report, type Status } from '../domain/report';

/** Contrato supuesto de la API. Si la API usa otros nombres, solo cambia este archivo. */
export interface ReportDto {
  id: number;
  category: string;
  status: string;
  description: string;
  address: string | null;
  latitude: number | string;
  longitude: number | string;
  photo: string | null;
  created_at: string;
}

export function mapReport(dto: ReportDto): Report {
  return {
    id: dto.id,
    category: dto.category in CATEGORIES ? (dto.category as Category) : 'other',
    status: dto.status in STATUSES ? (dto.status as Status) : 'pending',
    description: dto.description,
    address: dto.address || 'Dirección no disponible',
    // DRF serializa DecimalField como texto, por eso se convierte.
    latitude: Number(dto.latitude),
    longitude: Number(dto.longitude),
    photoUrl: dto.photo,
    createdAt: dto.created_at,
  };
}
