import { CATEGORIES, STATUSES, type Report } from '../domain/report';

interface Props {
  reports: Report[];
  onSelect: (id: number) => void;
}

/** Alternativa accesible por teclado a los pines del mapa. */
export function ReportList({ reports, onSelect }: Props) {
  if (reports.length === 0) return <p>No hay reportes con esos filtros.</p>;
  return (
    <ul className="list">
      {reports.map((report) => (
        <li key={report.id}>
          <button type="button" data-testid={`report-item-${report.id}`} onClick={() => onSelect(report.id)}>
            {CATEGORIES[report.category]} · {STATUSES[report.status]}
            <small>{report.address}</small>
          </button>
        </li>
      ))}
    </ul>
  );
}
