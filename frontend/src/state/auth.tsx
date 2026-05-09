import React, { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { clearSession, readUser, saveSession } from '../api'
import type { CurrentUser } from '../types'

type AuthState = {
  user: CurrentUser | null
  token: string
  login: (token: string, user: CurrentUser) => void
  logout: () => void
}

const AuthContext = createContext<AuthState | null>(null)

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<CurrentUser | null>(null)
  const [token, setToken] = useState<string>('')

  useEffect(() => {
    const stored = readUser<CurrentUser>()
    const storedToken = localStorage.getItem('multimodal_token') || ''
    if (stored && storedToken) {
      setUser(stored)
      setToken(storedToken)
    }
  }, [])

  const value = useMemo<AuthState>(() => ({
    user,
    token,
    login(nextToken, nextUser) {
      setToken(nextToken)
      setUser(nextUser)
      saveSession(nextToken, nextUser)
    },
    logout() {
      setToken('')
      setUser(null)
      clearSession()
    }
  }), [token, user])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) {
    throw new Error('AuthProvider 未加载')
  }
  return ctx
}
