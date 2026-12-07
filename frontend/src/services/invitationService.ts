import type { components } from '../api/schema'
import { apiClient, requireApiData } from '../api/client'

export type InvitationResponse = components['schemas']['MessageResponse']

export const inviteUserByEmail = async (
  inviterId: number,
  email: string,
): Promise<InvitationResponse> => {
  const { data, error, response } = await apiClient.POST('/users/{invitadorId}/invite', {
    params: { path: { invitadorId: inviterId } },
    body: { email },
  })

  return requireApiData(data, error, response, 'No se pudo enviar la invitación.')
}
