import type { components } from '../api/schema'
import { apiClient, requireApiData } from '../api/client'

export type UserProfile = components['schemas']['UserResponse']
export type UserSaldo = components['schemas']['SaldoCreditosResponse']

export const getUserProfile = async (userId: number): Promise<UserProfile> => {
  const { data, error, response } = await apiClient.GET('/users/{id}', {
    params: { path: { id: userId } },
  })

  return requireApiData(data, error, response, 'No se pudo obtener el perfil.')
}

export const getUserSaldo = async (userId: number): Promise<UserSaldo> => {
  const { data, error, response } = await apiClient.GET('/users/{userId}/saldo', {
    params: { path: { userId } },
  })

  return requireApiData(data, error, response, 'No se pudo obtener el saldo del usuario.')
}
