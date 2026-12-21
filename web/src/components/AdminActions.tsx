import { useState, type FormEvent } from 'react';
import { cambiarEstado, cambiarPrioridad } from '../api/adminApi';
import { SessionExpiredError } from '../api/client';
import { PRIORITIES, STATUSES, TRANSITIONS, type Priority, type Report, type ReportDetail, type Status } from '../domain/report';

interface Props {
  report: Report;
  onStatusChanged: (detail: ReportDetail) => void;
  onPriorityChanged: (report: Report) => void;
}

const MAX_COMMENT = 300;

/** Acciones del administrador sobre un reporte: cambiar estado (con comentario) y prioridad. */
export function AdminActions({ report, onStatusChanged, onPriorityChanged }: Props) {
  const nextStates = TRANSITIONS[report.status];
  const [estado, setEstado] = useState<Status | ''>(nextStates[0] ?? '');
  const [comentario, setComentario] = useState('');
  const [prioridad, setPrioridad] = useState<Priority>(report.priority);
  const [busy, setBusy] = useState<'estado' | 'prioridad' | null>(null);
  const [message, setMessage] = useState<{ type: 'ok' | 'error'; text: string } | null>(null);

  const fail = (e: unknown) => {
    if (e instanceof SessionExpiredError) return;
    setMessage({ type: 'error', text: e instanceof Error ? e.message : 'No fue posible guardar el cambio.' });
  };

  async function submitEstado(event: FormEvent) {
    event.preventDefault();
    if (!estado || !comentario.trim()) return;
    setBusy('estado');
    setMessage(null);
    try {
      const detail = await cambiarEstado(report.id, estado, comentario.trim());
      setComentario('');
      setEstado(TRANSITIONS[detail.status][0] ?? '');
      setMessage({ type: 'ok', text: `Estado cambiado a ${STATUSES[detail.status]}.` });
      onStatusChanged(detail);
    } catch (e) {
      fail(e);
    } finally {
      setBusy(null);
    }
  }

  async function submitPrioridad(event: FormEvent) {
    event.preventDefault();
    setBusy('prioridad');
    setMessage(null);
    try {
      const updated = await cambiarPrioridad(report.id, prioridad);
      setMessage({ type: 'ok', text: `Prioridad cambiada a ${PRIORITIES[updated.priority]}.` });
      onPriorityChanged(updated);
    } catch (e) {
      fail(e);
    } finally {
      setBusy(null);
    }
  }

  return (
    <section className="admin-actions" aria-label="Acciones del administrador">
      <h3>Gestionar reporte</h3>

      {nextStates.length > 0 ? (
        <form onSubmit={submitEstado} className="admin-form">
          <label>
            Nuevo estado
            <select data-testid="new-status" value={estado} onChange={(e) => setEstado(e.target.value as Status)}>
              {nextStates.map((s) => (
                <option key={s} value={s}>{STATUSES[s]}</option>
              ))}
            </select>
          </label>
          <label>
            Comentario
            <textarea
              data-testid="status-comment"
              value={comentario}
              maxLength={MAX_COMMENT}
              rows={3}
              placeholder="Ej.: Se envía cuadrilla a revisar"
              onChange={(e) => setComentario(e.target.value)}
              required
            />
            <small>{comentario.length}/{MAX_COMMENT}</small>
          </label>
          <button type="submit" data-testid="save-status" disabled={busy !== null || !comentario.trim()}>
            {busy === 'estado' ? 'Guardando…' : 'Cambiar estado'}
          </button>
        </form>
      ) : (
        <p className="muted">Este reporte está {STATUSES[report.status].toLowerCase()} y ya no cambia de estado.</p>
      )}

      <form onSubmit={submitPrioridad} className="admin-form inline">
        <label>
          Prioridad
          <select data-testid="new-priority" value={prioridad} onChange={(e) => setPrioridad(e.target.value as Priority)}>
            {Object.entries(PRIORITIES).map(([key, text]) => (
              <option key={key} value={key}>{text}</option>
            ))}
          </select>
        </label>
        <button type="submit" data-testid="save-priority" disabled={busy !== null || prioridad === report.priority}>
          {busy === 'prioridad' ? 'Guardando…' : 'Guardar'}
        </button>
      </form>

      {message && (
        <p className={message.type === 'ok' ? 'msg-ok' : 'msg-error'} role={message.type === 'ok' ? 'status' : 'alert'}>
          {message.text}
        </p>
      )}
    </section>
  );
}
