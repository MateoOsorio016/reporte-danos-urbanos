import { useEffect, useState } from 'react';
import { fetchCategorias } from '../api/categoriasApi';
import { SessionExpiredError } from '../api/client';
import type { Categoria } from '../domain/report';

export function useCategorias() {
  const [categorias, setCategorias] = useState<Categoria[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const controller = new AbortController();
    fetchCategorias(controller.signal)
      .then(setCategorias)
      .catch((e) => {
        if (!controller.signal.aborted && !(e instanceof SessionExpiredError)) {
          setError('No fue posible cargar las categorías.');
        }
      });
    return () => controller.abort();
  }, []);

  return { categorias, error };
}
