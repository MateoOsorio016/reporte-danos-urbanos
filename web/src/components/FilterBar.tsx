import { CATEGORIES, STATUSES, type Filters } from '../domain/report';

interface Props {
  filters: Filters;
  onChange: (filters: Filters) => void;
}

interface SelectProps {
  label: string;
  testId: string;
  value: string;
  options: Record<string, string>;
  onSelect: (value: string) => void;
}

function Select({ label, testId, value, options, onSelect }: SelectProps) {
  return (
    <label>
      {label}
      <select data-testid={testId} value={value} onChange={(e) => onSelect(e.target.value)}>
        <option value="">Todos</option>
        {Object.entries(options).map(([key, text]) => (
          <option key={key} value={key}>{text}</option>
        ))}
      </select>
    </label>
  );
}

export function FilterBar({ filters, onChange }: Props) {
  return (
    <div className="filters">
      <Select label="Categoría" testId="filter-category" value={filters.category} options={CATEGORIES}
        onSelect={(v) => onChange({ ...filters, category: v as Filters['category'] })} />
      <Select label="Estado" testId="filter-status" value={filters.status} options={STATUSES}
        onSelect={(v) => onChange({ ...filters, status: v as Filters['status'] })} />
    </div>
  );
}
