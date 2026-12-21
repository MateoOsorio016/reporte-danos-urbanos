import type { Categoria } from '../domain/report';
import type { ReportDto } from './mapReport';

const sample = (
  id: number, categoria: number, categoria_nombre: string, estado: string, descripcion: string,
  direccion: string, latitud: number, longitud: number,
): ReportDto => ({
  id, categoria, categoria_nombre, estado, descripcion, direccion, latitud, longitud,
  foto: null, fecha_creacion: '2026-12-01T10:00:00-05:00',
});

/** Datos ficticios con el formato de la API, usados en las pruebas. */
export const SAMPLE_CATEGORIAS: Categoria[] = [
  { id: 1, nombre: 'Hueco en la vía', descripcion: '' },
  { id: 2, nombre: 'Alumbrado público', descripcion: '' },
  { id: 3, nombre: 'Basura', descripcion: '' },
];

export const SAMPLE_REPORTS: ReportDto[] = [
  sample(1, 1, 'Hueco en la vía', 'PENDIENTE', 'Hueco grande en el carril derecho', 'Dirección de ejemplo 1', 4.6486, -74.0628),
  sample(2, 2, 'Alumbrado público', 'EN_REVISION', 'Poste sin luz hace una semana', 'Dirección de ejemplo 2', 4.6533, -74.0836),
  sample(3, 3, 'Basura', 'EN_PROCESO', 'Acumulación de basura en la esquina', 'Dirección de ejemplo 3', 4.6097, -74.0817),
  sample(4, 1, 'Hueco en la vía', 'RESUELTO', 'Hueco reparado frente al parque', 'Dirección de ejemplo 4', 4.6682, -74.0539),
];
