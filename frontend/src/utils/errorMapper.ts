import { getUserFacingError as getApiUserFacingError } from '../api/client'

export const mapRequestError = (error: unknown, fallbackMessage: string): string =>
  getApiUserFacingError(error, fallbackMessage)

