import type { components } from './schema'
import { apiClient, requireApiData } from './client'

export type Player = components['schemas']['PlayerResponse']
export type PlayerPage = components['schemas']['PlayerPageResponse']

export interface PlayersQuery {
  page?: number
  limit?: number
  league?: number
  team?: number
  position?: string
}

export const getPlayersPage = async (
  query: PlayersQuery = {},
  signal?: AbortSignal,
): Promise<PlayerPage> => {
  const result = await apiClient.GET('/players', {
    params: { query },
    signal,
  })

  return requireApiData(
    result.data,
    result.error,
    result.response,
    'No se pudo cargar el catálogo de jugadores.',
  )
}

export const getPlayers = async (signal?: AbortSignal): Promise<Player[]> => {
  const page = await getPlayersPage({}, signal)
  return page.items
}

export const getAllPlayers = async (signal?: AbortSignal): Promise<Player[]> => {
  const firstPage = await getPlayersPage({ page: 1, limit: 100 }, signal)
  if (firstPage.totalPages <= 1) {
    return firstPage.items
  }

  const remainingPages = await Promise.all(
    Array.from({ length: firstPage.totalPages - 1 }, (_, index) =>
      getPlayersPage({ page: index + 2, limit: 100 }, signal),
    ),
  )

  return [...firstPage.items, ...remainingPages.flatMap(({ items }) => items)]
}
