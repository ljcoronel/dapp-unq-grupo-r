import type { components } from '../api/schema'
import { apiClient, requireApiData } from '../api/client'

export type Portfolio = components['schemas']['PortfolioResponse']

export const getPortfolio = async (userId: number, signal?: AbortSignal): Promise<Portfolio> => {
  const { data, error, response } = await apiClient.GET('/users/{usuarioId}/portfolio', {
    params: { path: { usuarioId: userId } },
    signal,
  })

  return requireApiData(data, error, response, 'No se pudo obtener el portfolio.')
}
