import { STATUSES, categoryLabel, type Categoria, type Report } from '../domain/report';

interface Props {
  reports: Report[];
  categorias: Categoria[];
  onSelect: (id: number) => void;
}

/** Alternativa accesible por teclado a los pines del mapa. */
export function ReportList({ reports, categorias, onSelect }: Props) {
  if (reports.length === 0) return <p>No hay reportes con esos filtros.</p>;
  return (
    <ul className="list">
      {reports.map((report) => (
        <li key={report.id}>
          <button type="button" data-testid={`report-item-${report.id}`} onClick={() => onSelect(report.id)}>
            {categoryLabel(report, categorias)} · {STATUSES[report.status]}
            <small>{report.address}</small>
          </button>
        </li>
      ))}
    </ul>
  );
}
