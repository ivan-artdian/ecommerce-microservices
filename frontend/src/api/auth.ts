import api from './axios'

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  userId: string
  email: string
  roles: string[]
}

export const register = (email: string, password: string, firstName: string, lastName: string) =>
  api.post<AuthResponse>('/auth/register', { email, password, firstName, lastName })

export const registerAdmin = (email: string, password: string, firstName: string, lastName: string) =>
  api.post<AuthResponse>('/auth/register-admin', { email, password, firstName, lastName })

export const login = (email: string, password: string) =>
  api.post<AuthResponse>('/auth/login', { email, password })

export const logout = () => api.post('/auth/logout')

export const refresh = (refreshToken: string) =>
  api.post<AuthResponse>('/auth/refresh', { refreshToken })
