import { STATUSES, STATUS_COLORS, type Status } from '../domain/report';
import { useEstadisticas } from '../hooks/useEstadisticas';

interface BarProps {
  label: string;
  value: number;
  max: number;
  color: string;
}

function Bar({ label, value, max, color }: BarProps) {
  const width = max > 0 ? Math.max((value / max) * 100, value > 0 ? 4 : 0) : 0;
  return (
    <li className="bar-row">
      <span className="bar-label">{label}</span>
      <span className="bar-track"><span className="bar-fill" style={{ width: `${width}%`, background: color }} /></span>
      <span className="bar-value">{value}</span>
    </li>
  );
}

/** Panel de estadísticas para el administrador: GET /reportes/estadisticas/ */
export function StatsPanel() {
  const { stats, error } = useEstadisticas();

  if (error) return <p role="alert">{error}</p>;
  if (!stats) return <p role="status">Cargando estadísticas…</p>;

  const estados = (Object.keys(STATUSES) as Status[]).map((s) => [s, stats.por_estado[s] ?? 0] as const);
  const categorias = Object.entries(stats.por_categoria).sort((a, b) => b[1] - a[1]);
  const maxEstado = Math.max(0, ...estados.map(([, v]) => v));
  const maxCategoria = Math.max(0, ...categorias.map(([, v]) => v));
  const resueltos = stats.por_estado.RESUELTO ?? 0;

  return (
    <section className="stats" data-testid="stats" aria-label="Estadísticas">
      <div className="kpis">
        <div className="kpi">
          <span className="kpi-value" data-testid="stats-total">{stats.total}</span>
          <span className="kpi-label">Reportes</span>
        </div>
        <div className="kpi">
          <span className="kpi-value">{stats.total ? Math.round((resueltos / stats.total) * 100) : 0}%</span>
          <span className="kpi-label">Resueltos</span>
        </div>
        <div className="kpi">
          <span className="kpi-value" data-testid="stats-hours">
            {stats.horas_promedio_resolucion ?? '—'}
          </span>
          <span className="kpi-label">Horas promedio para resolver</span>
        </div>
      </div>

      <h3>Por estado</h3>
      <ul className="bars">
        {estados.map(([s, v]) => (
          <Bar key={s} label={STATUSES[s]} value={v} max={maxEstado} color={STATUS_COLORS[s]} />
        ))}
      </ul>

      <h3>Por categoría</h3>
      {categorias.length === 0 ? (
        <p className="muted">Sin reportes todavía.</p>
      ) : (
        <ul className="bars">
          {categorias.map(([nombre, v]) => (
            <Bar key={nombre} label={nombre} value={v} max={maxCategoria} color="#1565c0" />
          ))}
        </ul>
      )}
    </section>
  );
}
