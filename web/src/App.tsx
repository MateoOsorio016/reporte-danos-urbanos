import { useState } from 'react';
import { AuthProvider, useAuth } from './auth/AuthContext';
import { FilterBar } from './components/FilterBar';
import { LoginForm } from './components/LoginForm';
import { ReportDetail } from './components/ReportDetail';
import { ReportList } from './components/ReportList';
import { ReportMap } from './components/ReportMap';
import { categoryLabel, filterReports, type Filters } from './domain/report';
import { useCategorias } from './hooks/useCategorias';
import { useReports } from './hooks/useReports';

function Dashboard() {
  const { usuario, logout } = useAuth();
  const { reports, loading, error } = useReports();
  const { categorias, error: categoriasError } = useCategorias();
  const [filters, setFilters] = useState<Filters>({ category: '', status: '' });
  const [selectedId, setSelectedId] = useState<number | null>(null);

  const visible = filterReports(reports, filters);
  const selected = visible.find((report) => report.id === selectedId);

  return (
    <div className="layout">
      <aside>
        <header className="topbar">
          <h1>Daños urbanos</h1>
          <div className="user">
            <span data-testid="user-name">{usuario?.username}</span>
            <button type="button" data-testid="logout" onClick={logout}>Salir</button>
          </div>
        </header>
        <FilterBar filters={filters} categorias={categorias} onChange={setFilters} />
        {categoriasError && <p role="alert">{categoriasError}</p>}
        {loading && <p role="status">Cargando…</p>}
        {error && <p role="alert">{error}</p>}
        {!loading && !error && (
          <>
            <p data-testid="count">Reportes: {visible.length}</p>
            {selected ? (
              <ReportDetail
                report={selected}
                categoryName={categoryLabel(selected, categorias)}
                onClose={() => setSelectedId(null)}
              />
            ) : (
              <ReportList reports={visible} categorias={categorias} onSelect={setSelectedId} />
            )}
          </>
        )}
      </aside>
      <main>
        <ReportMap reports={visible} categorias={categorias} onSelect={setSelectedId} />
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
