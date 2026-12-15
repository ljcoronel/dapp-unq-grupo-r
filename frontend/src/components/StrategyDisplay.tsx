import type { StrategyState } from '../services/strategyService'

interface StrategyDisplayProps {
  strategy: StrategyState
}

const metricLabels: Record<string, string> = {
  GOALS: 'Goles',
  ASSISTS: 'Asistencias',
  PASS_SUCCESS_PERCENTAGE: 'Porcentaje de pases exitosos',
  AERIALS_WON: 'Duelos aéreos ganados',
  TIMES_MAN_OF_THE_MATCH: 'Jugador del partido',
  MINUTES_PLAYED: 'Minutos jugados',
  APPEARANCES: 'Apariciones',
}

type StrategyConfig = NonNullable<StrategyState['actual']>

interface StrategyCardProps {
  title: string
  config: StrategyConfig
  isPending?: boolean
}

const getStrategyName = (estrategia?: string) => {
  if (estrategia === 'ESTRATEGIA_A') {
    return 'Estrategia A'
  }
  if (estrategia === 'ESTRATEGIA_B') {
    return 'Estrategia B'
  }
  return 'Estrategia no disponible'
}

const StrategyCard = ({ title, config, isPending = false }: StrategyCardProps) => {
  const weights = config.pesos ?? {}
  const strategyName = getStrategyName(config.estrategia)

  return (
    <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
      <div className="border-b border-slate-200 px-5 py-4">
        <div className="flex items-center justify-between gap-2">
          <p className="text-sm text-slate-500">{title}</p>
          {isPending && (
            <span className="rounded-full bg-amber-100 px-2.5 py-0.5 text-xs font-medium text-amber-800">
              Pendiente
            </span>
          )}
        </div>
        <h2 className="mt-1 text-lg font-semibold text-slate-900">{strategyName}</h2>
        {!isPending && config.vigenteDesde && (
          <p className="mt-1 text-xs text-slate-500">
            Vigente desde {new Date(config.vigenteDesde).toLocaleString('es-AR')}
          </p>
        )}
      </div>
      <dl className="divide-y divide-slate-100">
        {Object.entries(weights).map(([metric, weight]) => (
          <div key={metric} className="flex items-center justify-between gap-4 px-5 py-3 text-sm">
            <dt className="text-slate-600">{metricLabels[metric] ?? metric}</dt>
            <dd className="font-semibold tabular-nums text-slate-900">
              {weight === undefined ? 'Peso no disponible' : `${weight.toLocaleString('es-AR')}%`}
            </dd>
          </div>
        ))}
        {Object.keys(weights).length === 0 && (
          <p className="px-5 py-4 text-sm text-slate-500">La estrategia no informa ponderaciones.</p>
        )}
      </dl>
    </section>
  )
}

const StrategyDisplay = ({ strategy }: StrategyDisplayProps) => {
  const currentConfig: StrategyConfig | undefined =
    strategy.actual ??
    (!strategy.pendiente && strategy.estrategia
      ? {
          estrategia: strategy.estrategia,
          pesos: strategy.pesos,
          vigenteDesde: strategy.vigenteDesde ?? undefined,
        }
      : undefined)

  return (
    <div className="space-y-6">
      {currentConfig && <StrategyCard title="Estrategia actual" config={currentConfig} />}
      {strategy.pendiente && <StrategyCard title="Estrategia pendiente" config={strategy.pendiente} isPending />}
    </div>
  )
}

export default StrategyDisplay
