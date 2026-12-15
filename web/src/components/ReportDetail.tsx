import { CATEGORIES, STATUSES, STATUS_COLORS, type Report } from '../domain/report';

interface Props {
  report: Report;
  onClose: () => void;
}

export function ReportDetail({ report, onClose }: Props) {
  return (
    <section className="detail" data-testid="report-detail" aria-label="Detalle del reporte">
      <button type="button" data-testid="close-detail" onClick={onClose}>Cerrar</button>
      <h2>{CATEGORIES[report.category]}</h2>
      <span className="badge" style={{ background: STATUS_COLORS[report.status] }}>
        {STATUSES[report.status]}
      </span>
      {report.photoUrl ? (
        <img src={report.photoUrl} alt={`Foto del reporte ${report.id}`} />
      ) : (
        <p className="no-photo">Sin foto disponible</p>
      )}
      <p>{report.description}</p>
      <p><strong>Dirección:</strong> {report.address}</p>
    </section>
  );
}
