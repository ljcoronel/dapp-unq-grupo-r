interface CotizacionCreditoProps {
  value?: number | null
  origin?: string | null
  compact?: boolean
}

const formatCredits = (value: number) =>
  value.toLocaleString('es-AR', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })

const CotizacionCredito = ({ value, origin, compact = false }: CotizacionCreditoProps) => {
  if (value == null || !Number.isFinite(value)) {
    return (
      <span className="inline-flex rounded-md border border-amber-200 bg-amber-50 px-2 py-1 text-xs font-semibold text-amber-900">
        Cotización no disponible
      </span>
    )
  }

  const source = origin?.trim() || 'Fuente no disponible'

  return (
    <div className={compact ? 'text-right' : 'flex flex-col items-start gap-0.5'}>
      <span className="market-number font-bold tabular-nums text-stadium-950">
        {formatCredits(value)} <span className="text-xs font-semibold text-stadium-600">cr.</span>
      </span>
      <span className="text-xs text-stadium-600">Fuente: {source}</span>
    </div>
  )
}

export default CotizacionCredito
