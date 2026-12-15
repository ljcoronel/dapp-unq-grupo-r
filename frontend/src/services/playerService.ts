import type { components } from '../api/schema'
import { apiClient, requireApiData } from '../api/client'
import {
  getAllPlayers as fetchAllPlayers,
  getPlayers as fetchPlayers,
  getPlayersPage,
  type PlayerPage,
  type PlayersQuery,
} from '../api/players'

export type Player = components['schemas']['PlayerResponse']
export type Valuation = components['schemas']['ValuationResponse']
export type { PlayerPage, PlayersQuery }

export { getPlayersPage }

export const getPlayers = async (signal?: AbortSignal): Promise<Player[]> => {
  return fetchPlayers(signal)
}

export const getAllPlayers = async (signal?: AbortSignal): Promise<Player[]> => {
  return fetchAllPlayers(signal)
}

export const getCurrentValuation = async (
  playerId: number,
  userId: number,
): Promise<Valuation> => {
  const { data, error, response } = await apiClient.GET(
    '/players/{playerId}/quotes/{userId}/current',
    { params: { path: { playerId, userId } } },
  )

  return requireApiData(data, error, response, 'No se pudo obtener la cotización actual.')
}

export const getPlayerValuations = async (
  playerId: number,
  userId: number,
): Promise<Valuation[]> => {
  const { data, error, response } = await apiClient.GET(
    '/players/{playerId}/quotes/{userId}',
    { params: { path: { playerId, userId } } },
  )

  return requireApiData(data, error, response, 'No se pudieron obtener las cotizaciones.')
}

export const getClosestValuation = async (
  playerId: number,
  userId: number,
  date: string,
): Promise<Valuation> => {
  const { data, error, response } = await apiClient.GET(
    '/players/{playerId}/quotes/{userId}/closest',
    { params: { path: { playerId, userId }, query: { date } } },
  )

  return requireApiData(data, error, response, 'No se pudo obtener la cotización solicitada.')
}
