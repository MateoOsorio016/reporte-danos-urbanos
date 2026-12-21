import { useEffect, useState } from 'react';
import { fetchEstadisticas } from '../api/adminApi';
import { SessionExpiredError } from '../api/client';
import type { Estadisticas } from '../domain/report';

export function useEstadisticas() {
  const [stats, setStats] = useState<Estadisticas | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const controller = new AbortController();
    fetchEstadisticas(controller.signal)
      .then(setStats)
      .catch((e) => {
        if (!controller.signal.aborted && !(e instanceof SessionExpiredError)) {
          setError(e instanceof Error ? e.message : 'No fue posible cargar las estadísticas.');
        }
      });
    return () => controller.abort();
  }, []);

  return { stats, error };
}
