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

/** Mismas reglas que backend/reportes/servicios.py (TRANSICIONES_VALIDAS). */
export const TRANSITIONS: Record<Status, Status[]> = {
  PENDIENTE: ['EN_REVISION', 'RECHAZADO'],
  EN_REVISION: ['EN_PROCESO', 'RECHAZADO'],
  EN_PROCESO: ['RESUELTO'],
  RESUELTO: [],
  RECHAZADO: [],
};

export const PRIORITIES = {
  BAJA: 'Baja',
  MEDIA: 'Media',
  ALTA: 'Alta',
} as const;

export type Priority = keyof typeof PRIORITIES;

export const PRIORITY_COLORS: Record<Priority, string> = {
  BAJA: '#607d8b',
  MEDIA: '#f9a825',
  ALTA: '#c62828',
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
  priority: Priority;
  citizen: string;
  description: string;
  address: string;
  latitude: number;
  longitude: number;
  photoUrl: string | null;
  createdAt: string;
}

export interface HistoryEntry {
  from: Status;
  to: Status;
  comment: string;
  user: string;
  date: string;
}

export interface ReportDetail extends Report {
  history: HistoryEntry[];
}

/** Respuesta de GET /reportes/estadisticas/. */
export interface Estadisticas {
  total: number;
  por_estado: Partial<Record<Status, number>>;
  por_categoria: Record<string, number>;
  horas_promedio_resolucion: number | null;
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

export const isAdmin = (rol: string | undefined) => rol === 'ADMINISTRADOR';
