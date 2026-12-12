interface BadgePosicionProps {
  position?: string | null
}

const abbreviations: Record<string, string> = {
  arquero: 'ARQ',
  defensor: 'DEF',
  mediocampista: 'MED',
  delantero: 'DEL',
  golero: 'ARQ',
}

const BadgePosicion = ({ position }: BadgePosicionProps) => {
  const normalized = position?.trim()
  if (!normalized) {
    return (
      <span className="inline-flex rounded-full border border-amber-200 bg-amber-50 px-2 py-1 text-xs font-semibold text-amber-900">
        Posición no disponible
      </span>
    )
  }

  const abbreviation =
    abbreviations[normalized.toLocaleLowerCase('es-AR')] ??
    normalized.slice(0, 3).toLocaleUpperCase('es-AR')

  return (
    <span
      className="inline-flex items-center rounded-full border border-stadium-200 bg-stadium-100 px-2 py-1 text-xs font-bold text-stadium-800"
      aria-label={`Posición: ${normalized}`}
      title={normalized}
    >
      {abbreviation}
    </span>
  )
}

export default BadgePosicion
