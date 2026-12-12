import BadgePosicion from '../../components/ui/BadgePosicion'
import type { Player } from '../../types/market'

interface PlayerMarketIdentityProps {
  player: Player
  compact?: boolean
}

const PlayerMarketIdentity = ({ player, compact = false }: PlayerMarketIdentityProps) => (
  <div className={compact ? 'min-w-0' : 'space-y-2'}>
    <div className="flex min-w-0 items-center gap-2">
      <p className="truncate font-semibold text-slate-900" title={player.name}>
        {player.name?.trim() || 'Nombre no disponible'}
      </p>
      <BadgePosicion position={player.position} />
    </div>
    <p className="truncate text-xs text-slate-500">
      {player.team?.name?.trim() || 'Equipo no disponible'}
      {' · '}
      {player.league?.nombre?.trim() || 'Liga no disponible'}
    </p>
  </div>
)

export default PlayerMarketIdentity
