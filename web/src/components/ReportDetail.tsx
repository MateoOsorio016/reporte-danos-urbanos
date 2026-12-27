import { useEffect, useState } from 'react';
import { fetchReportDetail } from '../api/adminApi';
import {
  PRIORITIES, PRIORITY_COLORS, STATUSES, STATUS_COLORS,
  type HistoryEntry, type Report, type ReportDetail as Detail,
} from '../domain/report';
import { AdminActions } from './AdminActions';

interface Props {
  report: Report;
  categoryName: string;
  onClose: () => void;
  /** Si es true se muestran las acciones de administrador. */
  admin?: boolean;
  onUpdated?: (report: Report) => void;
}

const formatDate = (iso: string) => {
  const date = new Date(iso);
  return Number.isNaN(date.getTime()) ? iso : date.toLocaleString('es-CO', { dateStyle: 'medium', timeStyle: 'short' });
};

export function ReportDetail({ report, categoryName, onClose, admin = false, onUpdated }: Props) {
  const [history, setHistory] = useState<HistoryEntry[] | null>(null);

  // Historial de seguimientos: GET /reportes/{id}/
  useEffect(() => {
    const controller = new AbortController();
    setHistory(null);
    fetchReportDetail(report.id, controller.signal)
      .then((detail) => setHistory(detail.history))
      .catch(() => {
        if (!controller.signal.aborted) setHistory([]);
      });
    return () => controller.abort();
  }, [report.id]);

  const handleStatusChanged = (detail: Detail) => {
    setHistory(detail.history);
    onUpdated?.(detail);
  };

  return (
    <section className="detail" data-testid="report-detail" aria-label="Detalle del reporte">
      <button type="button" className="volver" data-testid="close-detail" onClick={onClose}>Volver a la lista</button>
      <h2>{categoryName} <span className="detalle-id">#{report.id}</span></h2>
      <div className="badges">
        <span className="badge" data-testid="detail-status" style={{ background: STATUS_COLORS[report.status] }}>
          {STATUSES[report.status]}
        </span>
        <span className="badge" data-testid="detail-priority" style={{ background: PRIORITY_COLORS[report.priority] }}>
          Prioridad {PRIORITIES[report.priority].toLowerCase()}
        </span>
      </div>
      {report.photoUrl ? (
        <img src={report.photoUrl} alt={`Foto del reporte ${report.id}`} />
      ) : (
        <p className="no-photo">Sin foto disponible</p>
      )}
      <p className="descripcion">{report.description}</p>
      <dl className="datos">
        <dt>Dirección</dt>
        <dd>{report.address || 'Sin dirección'}</dd>
        {report.citizen && (
          <>
            <dt>Reportado por</dt>
            <dd>{report.citizen}</dd>
          </>
        )}
      </dl>

      {admin && (
        <AdminActions
          key={report.id}
          report={report}
          onStatusChanged={handleStatusChanged}
          onPriorityChanged={(updated) => onUpdated?.(updated)}
        />
      )}

      <section className="history" aria-label="Historial">
        <h3>Historial</h3>
        {history === null && <p className="muted">Cargando historial…</p>}
        {history?.length === 0 && <p className="muted">Sin cambios de estado todavía.</p>}
        {history && history.length > 0 && (
          <ol data-testid="history">
            {history.map((h, i) => (
              <li key={i}>
                <strong>{STATUSES[h.from]} → {STATUSES[h.to]}</strong>
                {h.comment && <p>{h.comment}</p>}
                <small>{h.user} · {formatDate(h.date)}</small>
              </li>
            ))}
          </ol>
        )}
      </section>
    </section>
  );
}
