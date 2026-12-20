export const STATUSES = {
  PENDIENTE: 'Pendiente',
  EN_REVISION: 'En revisión',
  EN_PROCESO: 'En proceso',
  RESUELTO: 'Resuelto',
  RECHAZADO: 'Rechazado',
} as const;

export type Status = keyof typeof STATUSES;

export const STATUS_COLORS: Record<Status, string> = {
  PENDIENTE: '#c62828',
  EN_REVISION: '#ef6c00',
  EN_PROCESO: '#1565c0',
  RESUELTO: '#2e7d32',
  RECHAZADO: '#616161',
};

/** Categoría que viene de GET /categorias/. */
export interface Categoria {
  id: number;
  nombre: string;
  descripcion: string;
}

export interface Report {
  id: number;
  categoryId: number;
  categoryName: string;
  status: Status;
  description: string;
  address: string;
  latitude: number;
  longitude: number;
  photoUrl: string | null;
  createdAt: string;
}

export interface Filters {
  /** id de la categoría como texto ('' = todas), tal como lo entrega el <select>. */
  category: string;
  status: Status | '';
}

export function filterReports(reports: Report[], filters: Filters): Report[] {
  return reports.filter(
    (report) =>
      (!filters.category || String(report.categoryId) === filters.category) &&
      (!filters.status || report.status === filters.status),
  );
}

/** Nombre de la categoría: el de la lista de categorías si existe, si no el que trae el reporte. */
export function categoryLabel(report: Report, categorias: Categoria[]): string {
  return categorias.find((c) => c.id === report.categoryId)?.nombre ?? report.categoryName;
}
