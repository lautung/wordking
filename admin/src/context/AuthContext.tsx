import { createContext, useContext, useState, useEffect, useCallback, type ReactNode } from 'react'
import type { UserDto } from '../api/types'
import * as api from '../api/services'

interface AuthState {
  user: UserDto | null
  token: string | null
  isAuthenticated: boolean
  loading: boolean
}

interface AuthContextValue extends AuthState {
  login: (email: string, password: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<AuthState>({
    user: null,
    token: localStorage.getItem('token'),
    isAuthenticated: false,
    loading: true,
  })

  useEffect(() => {
    const token = localStorage.getItem('token')
    if (!token) {
      setState((s) => ({ ...s, loading: false }))
      return
    }
    api
      .getCurrentUser()
      .then((user) => {
        setState({ user, token, isAuthenticated: true, loading: false })
      })
      .catch(() => {
        localStorage.removeItem('token')
        setState({ user: null, token: null, isAuthenticated: false, loading: false })
      })
  }, [])

  const login = useCallback(async (email: string, password: string) => {
    const authResponse = await api.login(email, password)
    localStorage.setItem('token', authResponse.token)
    setState({
      user: authResponse.user,
      token: authResponse.token,
      isAuthenticated: true,
      loading: false,
    })
  }, [])

  const logout = useCallback(() => {
    localStorage.removeItem('token')
    setState({ user: null, token: null, isAuthenticated: false, loading: false })
  }, [])

  return <AuthContext.Provider value={{ ...state, login, logout }}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
