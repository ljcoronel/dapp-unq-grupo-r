import { getRanking } from '../api/ranking'
import type { RankingPage, RankingQuery } from '../api/ranking'
import { getPlayers } from '../api/players'

export interface RankingFilterOptions {
  leagues: string[]
  teams: string[]
  positions: string[]
}

const sortedUniqueValues = (values: (string | undefined)[]) =>
  [...new Set(values.filter((value): value is string => Boolean(value?.trim())))]
    .sort((left, right) => left.localeCompare(right, 'es', { sensitivity: 'base' }))

export const getRankingFilterOptions = async (): Promise<RankingFilterOptions> => {
  try {
    const players = await getPlayers()
    return {
      leagues: sortedUniqueValues(players.map((player) => player.league?.nombre)),
      teams: sortedUniqueValues(players.map((player) => player.team?.name)),
      positions: sortedUniqueValues(players.map((player) => player.position)),
    }
  } catch {
    throw new Error('No se pudieron cargar los filtros.')
  }
}

export const getRankingPage = async (
  query: RankingQuery,
  signal?: AbortSignal,
): Promise<RankingPage> => {
  try {
    return await getRanking(query, signal)
  } catch {
    throw new Error('No se pudo cargar el ranking. Intente nuevamente.')
  }
}
