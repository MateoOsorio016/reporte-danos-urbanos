import type { Categoria } from '../domain/report';
import { apiGet } from './client';

interface Page<T> {
  results: T[];
}

/** GET /categorias/ (requiere token). Acepta lista simple o respuesta paginada. */
export async function fetchCategorias(signal?: AbortSignal): Promise<Categoria[]> {
  const body = await apiGet<Categoria[] | Page<Categoria>>('categorias/', signal);
  const lista = Array.isArray(body) ? body : body.results;
  return lista.map((c) => ({ id: c.id, nombre: c.nombre, descripcion: c.descripcion ?? '' }));
}
