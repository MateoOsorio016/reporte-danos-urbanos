import { useCallback, useEffect, useState } from 'react';
import { SessionExpiredError } from '../api/client';
import { fetchReports } from '../api/reportsApi';
import type { Report } from '../domain/report';

export function useReports() {
  const [reports, setReports] = useState<Report[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const controller = new AbortController();
    fetchReports(controller.signal)
      .then(setReports)
      .catch((e) => {
        if (!controller.signal.aborted && !(e instanceof SessionExpiredError)) {
          setError('No fue posible cargar los reportes.');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, []);

  /** Reemplaza un reporte en la lista (después de cambiar su estado o prioridad). */
  const updateReport = useCallback((updated: Report) => {
    setReports((current) => current.map((r) => (r.id === updated.id ? { ...r, ...updated } : r)));
  }, []);

  return { reports, loading, error, updateReport };
}
