import type { components } from './schema'
import { apiClient, requireApiData } from './client'

export type RankingPage = components['schemas']['RankingPage']
export type RankingPlayer = components['schemas']['RankingPlayer']

export interface RankingQuery {
  page: number
  limit: number
  league?: string
  team?: string
  position?: string
}

export const getRanking = async (
  query: RankingQuery,
  signal?: AbortSignal,
): Promise<RankingPage> => {
  const result = await apiClient.GET('/players/ranking', {
    params: { query },
    signal,
  })

  return requireApiData(
    result.data,
    result.error,
    result.response,
    'No se pudo cargar el ranking.',
  )
}
