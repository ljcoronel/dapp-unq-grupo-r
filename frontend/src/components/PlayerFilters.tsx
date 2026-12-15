import type { PlayerFilters as Filters } from '../types/market'

export interface FilterOption {
  value: string
  label: string
}

interface PlayerFiltersProps {
  filters: Filters
  options: {
    leagues: FilterOption[]
    teams: FilterOption[]
    positions: string[]
  }
  onChange: (filters: Filters) => void
}

const PlayerFilters = ({ filters, options, onChange }: PlayerFiltersProps) => {
  const controls: Array<{
    key: keyof Filters
    label: string
    emptyLabel: string
    values: FilterOption[]
  }> = [
    { key: 'league', label: 'Liga', emptyLabel: 'Todas', values: options.leagues },
    { key: 'team', label: 'Equipo', emptyLabel: 'Todos', values: options.teams },
    {
      key: 'position',
      label: 'Posición',
      emptyLabel: 'Todas',
      values: options.positions.map((value) => ({ value, label: value })),
    },
  ]

  const hasActiveFilters = controls.some(({ key }) => Boolean(filters[key]))

  return (
    <div className="grid gap-4 rounded-xl border border-slate-200 bg-white p-4 shadow-sm sm:grid-cols-2 lg:grid-cols-4">
      {controls.map(({ key, label, emptyLabel, values }) => (
        <label key={key} className="block text-sm font-medium text-slate-700">
          {label}
          <select
            value={filters[key]}
            onChange={(event) => onChange({ ...filters, [key]: event.target.value })}
            className="mt-1.5 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
          >
            <option value="">{emptyLabel}</option>
            {values.map(({ value, label: optionLabel }) => (
              <option key={value} value={value}>{optionLabel}</option>
            ))}
          </select>
        </label>
      ))}
      <div className="flex items-end">
        <button
          type="button"
          disabled={!hasActiveFilters}
          onClick={() => onChange({ league: '', team: '', position: '' })}
          className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
        >
          Limpiar filtros
        </button>
      </div>
    </div>
  )
}

export default PlayerFilters
