import { createContext, useContext, useState } from 'react'
import { api, setToken } from './api'

const AuthContext = createContext(null)
const USER_KEY = 'lf_user'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem(USER_KEY))
    } catch {
      return null
    }
  })

  const save = (res) => {
    setToken(res.token)
    const u = { id: res.userId, name: res.name, email: res.email, role: res.role }
    localStorage.setItem(USER_KEY, JSON.stringify(u))
    setUser(u)
  }

  const login = async (email, password) => save(await api.login({ email, password }))
  const register = async (name, email, password) => save(await api.register({ name, email, password }))
  const logout = () => {
    setToken(null)
    localStorage.removeItem(USER_KEY)
    setUser(null)
  }

  return <AuthContext.Provider value={{ user, login, register, logout }}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
