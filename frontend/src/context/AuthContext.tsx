import { createContext, useContext, useState, useCallback, type ReactNode } from 'react'
import type { AuthResponse } from '../api/auth'
import { logout as apiLogout } from '../api/auth'

interface AuthUser {
  userId: string
  email: string
  roles: string[]
}

interface AuthContextValue {
  user: AuthUser | null
  isAdmin: boolean
  login: (data: AuthResponse) => void
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

function loadUser(): AuthUser | null {
  const raw = localStorage.getItem('auth_user')
  if (!raw) return null
  try {
    return JSON.parse(raw) as AuthUser
  } catch {
    return null
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(loadUser)

  const login = useCallback((data: AuthResponse) => {
    localStorage.setItem('access_token', data.accessToken)
    localStorage.setItem('refresh_token', data.refreshToken)
    const u: AuthUser = { userId: data.userId, email: data.email, roles: data.roles }
    localStorage.setItem('auth_user', JSON.stringify(u))
    setUser(u)
  }, [])

  const logout = useCallback(() => {
    apiLogout().catch(() => {})
    localStorage.removeItem('access_token')
    localStorage.removeItem('refresh_token')
    localStorage.removeItem('auth_user')
    setUser(null)
  }, [])

  const isAdmin = user?.roles.some((r) => r === 'ADMIN' || r === 'ROLE_ADMIN') ?? false

  return (
    <AuthContext.Provider value={{ user, isAdmin, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider')
  return ctx
}
