import type { ReportDto } from './mapReport';

const sample = (
  id: number, category: string, status: string, description: string,
  address: string, latitude: number, longitude: number,
): ReportDto => ({
  id, category, status, description, address, latitude, longitude,
  photo: null, created_at: '2026-12-01T10:00:00-05:00',
});

/** Datos ficticios para desarrollar y probar sin la API. */
export const SAMPLE_REPORTS: ReportDto[] = [
  sample(1, 'pothole', 'pending', 'Hueco grande en el carril derecho', 'Dirección de ejemplo 1', 4.6486, -74.0628),
  sample(2, 'lighting', 'in_review', 'Poste sin luz hace una semana', 'Dirección de ejemplo 2', 4.6533, -74.0836),
  sample(3, 'trash', 'in_progress', 'Acumulación de basura en la esquina', 'Dirección de ejemplo 3', 4.6097, -74.0817),
  sample(4, 'pothole', 'resolved', 'Hueco reparado frente al parque', 'Dirección de ejemplo 4', 4.6682, -74.0539),
];
