interface RankingPaginationProps {
  page: number
  totalPages: number
  total: number
  disabled: boolean
  onPageChange: (page: number) => void
}

const RankingPagination = ({
  page,
  totalPages,
  total,
  disabled,
  onPageChange,
}: RankingPaginationProps) => (
  <nav
    className="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white px-4 py-3 sm:flex-row sm:items-center sm:justify-between"
    aria-label="Paginación del ranking"
  >
    <p className="text-sm text-slate-600" aria-live="polite">
      Página {page} de {totalPages} · {total} jugadores
    </p>
    <div className="flex gap-2">
      <button
        type="button"
        disabled={disabled || page <= 1}
        onClick={() => onPageChange(page - 1)}
        className="flex-1 rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50 sm:flex-none"
      >
        Anterior
      </button>
      <button
        type="button"
        disabled={disabled || page >= totalPages}
        onClick={() => onPageChange(page + 1)}
        className="flex-1 rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50 sm:flex-none"
      >
        Siguiente
      </button>
    </div>
  </nav>
)

export default RankingPagination
