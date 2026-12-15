import type { RankingFilterOptions } from '../services/rankingService'

export interface RankingFiltersState {
  league: string
  team: string
  position: string
}

interface RankingFiltersProps {
  filters: RankingFiltersState
  options: RankingFilterOptions
  disabled: boolean
  onChange: (filters: RankingFiltersState) => void
  onClear: () => void
}

const RankingFilters = ({
  filters,
  options,
  disabled,
  onChange,
  onClear,
}: RankingFiltersProps) => {
  const controls = [
    { key: 'league' as const, label: 'Liga', values: options.leagues },
    { key: 'team' as const, label: 'Equipo', values: options.teams },
    { key: 'position' as const, label: 'Posición', values: options.positions },
  ]

  const hasActiveFilters = controls.some(({ key }) => Boolean(filters[key]))

  return (
    <div className="space-y-3 rounded-xl border border-stadium-200 bg-white p-4 shadow-sm">
      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
        {controls.map(({ key, label, values }) => (
          <label key={key} className="block text-sm font-medium text-stadium-700">
            {label}
            <select
              value={filters[key]}
              disabled={disabled}
              onChange={(event) => onChange({ ...filters, [key]: event.target.value })}
              className="mt-1.5 w-full rounded-lg border border-stadium-300 bg-white px-3 py-2 text-sm disabled:cursor-not-allowed disabled:opacity-60"
            >
              <option value="">Todas</option>
              {values.map((value) => (
                <option key={value} value={value}>{value}</option>
              ))}
            </select>
          </label>
        ))}
        <div className="flex items-end">
          <button
            type="button"
            disabled={disabled || !hasActiveFilters}
            onClick={onClear}
            className="w-full rounded-lg border border-stadium-300 px-3 py-2 text-sm font-medium text-stadium-700 hover:bg-stadium-50 disabled:cursor-not-allowed disabled:opacity-60"
          >
            Limpiar filtros
          </button>
        </div>
      </div>
      {controls.some(({ key }) => filters[key]) && (
        <div className="flex flex-wrap gap-2" aria-label="Filtros activos">
          {controls.map(({ key, label }) => filters[key] ? (
            <button
              key={key}
              type="button"
              disabled={disabled}
              onClick={() => onChange({ ...filters, [key]: '' })}
              className="inline-flex min-h-9 items-center gap-2 rounded-full border border-emerald-200 bg-emerald-50 px-3 py-1.5 text-xs font-semibold text-emerald-900"
              aria-label={`Eliminar filtro ${label}: ${filters[key]}`}
            >
              {label}: {filters[key]} <span aria-hidden="true">×</span>
            </button>
          ) : null)}
        </div>
      )}
    </div>
  )
}

export default RankingFilters
