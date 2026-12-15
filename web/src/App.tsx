import { useState } from 'react';
import { FilterBar } from './components/FilterBar';
import { ReportDetail } from './components/ReportDetail';
import { ReportList } from './components/ReportList';
import { ReportMap } from './components/ReportMap';
import { filterReports, type Filters } from './domain/report';
import { useReports } from './hooks/useReports';

export function App() {
  const { reports, loading, error } = useReports();
  const [filters, setFilters] = useState<Filters>({ category: '', status: '' });
  const [selectedId, setSelectedId] = useState<number | null>(null);

  const visible = filterReports(reports, filters);
  const selected = visible.find((report) => report.id === selectedId);

  return (
    <div className="layout">
      <aside>
        <h1>Daños urbanos</h1>
        <FilterBar filters={filters} onChange={setFilters} />
        {loading && <p role="status">Cargando…</p>}
        {error && <p role="alert">{error}</p>}
        {!loading && !error && (
          <>
            <p data-testid="count">Reportes: {visible.length}</p>
            {selected ? (
              <ReportDetail report={selected} onClose={() => setSelectedId(null)} />
            ) : (
              <ReportList reports={visible} onSelect={setSelectedId} />
            )}
          </>
        )}
      </aside>
      <main>
        <ReportMap reports={visible} onSelect={setSelectedId} />
      </main>
    </div>
  );
}
