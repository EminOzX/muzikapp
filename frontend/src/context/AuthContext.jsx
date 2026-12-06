import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { api } from '../api.js'

// Oturum bilgisini tüm bileşenlerle paylaşmak için Context API.
// Bileşenler useAuth() hook'u ile user, login, register, logout'a erişir.
const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  // Uygulama açılırken sunucuda geçerli bir oturum var mı diye bakılır.
  // Bu istek aynı zamanda CSRF çerezinin oluşmasını sağlar.
  useEffect(() => {
    api.get('/api/auth/me')
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  const login = useCallback(async (username, password) => {
    const u = await api.post('/api/auth/login', { username, password })
    setUser(u)
    return u
  }, [])

  const register = useCallback(async (form) => {
    const u = await api.post('/api/auth/register', form)
    setUser(u)
    return u
  }, [])

  const logout = useCallback(async () => {
    await api.post('/api/auth/logout')
    setUser(null)
  }, [])

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
