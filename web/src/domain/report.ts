export const CATEGORIES = {
  pothole: 'Hueco',
  lighting: 'Alumbrado',
  trash: 'Basura',
  other: 'Otro',
} as const;

export const STATUSES = {
  pending: 'Pendiente',
  in_review: 'En revisión',
  in_progress: 'En proceso',
  resolved: 'Resuelto',
} as const;

export type Category = keyof typeof CATEGORIES;
export type Status = keyof typeof STATUSES;

export const STATUS_COLORS: Record<Status, string> = {
  pending: '#c62828',
  in_review: '#ef6c00',
  in_progress: '#1565c0',
  resolved: '#2e7d32',
};

export interface Report {
  id: number;
  category: Category;
  status: Status;
  description: string;
  address: string;
  latitude: number;
  longitude: number;
  photoUrl: string | null;
  createdAt: string;
}

export interface Filters {
  category: Category | '';
  status: Status | '';
}

export function filterReports(reports: Report[], filters: Filters): Report[] {
  return reports.filter(
    (report) =>
      (!filters.category || report.category === filters.category) &&
      (!filters.status || report.status === filters.status),
  );
}
