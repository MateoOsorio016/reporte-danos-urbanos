import { STATUSES, STATUS_COLORS, categoryLabel, type Categoria, type Report } from '../domain/report';

interface Props {
  reports: Report[];
  categorias: Categoria[];
  onSelect: (id: number) => void;
}

/** Alternativa accesible por teclado a los pines del mapa. */
export function ReportList({ reports, categorias, onSelect }: Props) {
  if (reports.length === 0) return <p className="vacio">No hay reportes con esos filtros.</p>;
  return (
    <ul className="list">
      {reports.map((report) => (
        <li key={report.id}>
          <button type="button" data-testid={`report-item-${report.id}`} onClick={() => onSelect(report.id)}
            style={{ borderLeftColor: STATUS_COLORS[report.status] }}>
            <span className="item-cabecera">
              <span className="item-titulo">{categoryLabel(report, categorias)}</span>
              <span className="item-id">#{report.id}</span>
            </span>
            <span className="item-estado" style={{ color: STATUS_COLORS[report.status] }}>{STATUSES[report.status]}</span>
            <small>{report.address || 'Sin dirección'}</small>
          </button>
        </li>
      ))}
    </ul>
  );
}
