import { useState } from 'react';
import { AuthProvider, useAuth } from './auth/AuthContext';
import { FilterBar } from './components/FilterBar';
import { LoginForm } from './components/LoginForm';
import { ReportDetail } from './components/ReportDetail';
import { ReportList } from './components/ReportList';
import { ReportMap } from './components/ReportMap';
import { StatsPanel } from './components/StatsPanel';
import { STATUSES, STATUS_COLORS, categoryLabel, filterReports, isAdmin, type Filters, type Status } from './domain/report';
import { useCategorias } from './hooks/useCategorias';
import { useReports } from './hooks/useReports';

function Dashboard() {
  const { usuario, logout } = useAuth();
  const admin = isAdmin(usuario?.rol);
  const { reports, loading, error, updateReport } = useReports();
  const { categorias, error: categoriasError } = useCategorias();
  const [filters, setFilters] = useState<Filters>({ category: '', status: '' });
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [tab, setTab] = useState<'reportes' | 'estadisticas'>('reportes');

  const visible = filterReports(reports, filters);
  const selected = visible.find((report) => report.id === selectedId);

  return (
    <div className="layout">
      <aside>
        <header className="topbar">
          <div className="marca">
            <h1>Daños urbanos</h1>
            <span className="marca-sub">{admin ? 'Panel de administración' : 'Mis reportes'}</span>
          </div>
          <div className="user">
            <span data-testid="user-name">{usuario?.username}</span>
            <button type="button" data-testid="logout" onClick={logout}>Salir</button>
          </div>
        </header>
        <div className="franja" aria-hidden="true" />
        <div className="panel">
        {admin && (
          <nav className="tabs" aria-label="Secciones">
            <button type="button" data-testid="tab-reportes" aria-pressed={tab === 'reportes'}
              onClick={() => setTab('reportes')}>Reportes</button>
            <button type="button" data-testid="tab-estadisticas" aria-pressed={tab === 'estadisticas'}
              onClick={() => setTab('estadisticas')}>Estadísticas</button>
          </nav>
        )}
        {admin && tab === 'estadisticas' ? (
          <StatsPanel />
        ) : (
          <>
            <FilterBar filters={filters} categorias={categorias} onChange={setFilters} />
            {categoriasError && <p role="alert">{categoriasError}</p>}
            {loading && <p role="status">Cargando…</p>}
            {error && <p role="alert">{error}</p>}
            {!loading && !error && (
              <>
                <p className="conteo" data-testid="count">Reportes: {visible.length}</p>
                {selected ? (
                  <ReportDetail
                    report={selected}
                    categoryName={categoryLabel(selected, categorias)}
                    onClose={() => setSelectedId(null)}
                    admin={admin}
                    onUpdated={updateReport}
                  />
                ) : (
                  <ReportList reports={visible} categorias={categorias} onSelect={setSelectedId} />
                )}
              </>
            )}
          </>
        )}
        </div>
      </aside>
      <main>
        <ReportMap reports={visible} categorias={categorias} selected={selected} onSelect={setSelectedId} />
        <ul className="leyenda" aria-label="Estados">
          {(Object.keys(STATUSES) as Status[]).map((s) => (
            <li key={s}><span style={{ background: STATUS_COLORS[s] }} />{STATUSES[s]}</li>
          ))}
        </ul>
      </main>
    </div>
  );
}

function Root() {
  const { usuario } = useAuth();
  // key: al cambiar de usuario se vuelven a pedir los datos con el nuevo token.
  return usuario ? <Dashboard key={usuario.id} /> : <LoginForm />;
}

export function App() {
  return (
    <AuthProvider>
      <Root />
    </AuthProvider>
  );
}
