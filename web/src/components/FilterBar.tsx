import { STATUSES, type Categoria, type Filters } from '../domain/report';

interface Props {
  filters: Filters;
  categorias: Categoria[];
  onChange: (filters: Filters) => void;
}

interface SelectProps {
  label: string;
  testId: string;
  value: string;
  options: [string, string][];
  onSelect: (value: string) => void;
}

function Select({ label, testId, value, options, onSelect }: SelectProps) {
  return (
    <label>
      {label}
      <select data-testid={testId} value={value} onChange={(e) => onSelect(e.target.value)}>
        <option value="">Todos</option>
        {options.map(([key, text]) => (
          <option key={key} value={key}>{text}</option>
        ))}
      </select>
    </label>
  );
}

export function FilterBar({ filters, categorias, onChange }: Props) {
  return (
    <div className="filters">
      <Select label="Categoría" testId="filter-category" value={filters.category}
        options={categorias.map((c) => [String(c.id), c.nombre])}
        onSelect={(v) => onChange({ ...filters, category: v })} />
      <Select label="Estado" testId="filter-status" value={filters.status}
        options={Object.entries(STATUSES)}
        onSelect={(v) => onChange({ ...filters, status: v as Filters['status'] })} />
    </div>
  );
}
