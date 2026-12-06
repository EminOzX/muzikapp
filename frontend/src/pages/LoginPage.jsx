import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function LoginPage() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ username: '', password: '' })
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  if (user) return <Navigate to="/" replace />

  async function handleSubmit(e) {
    e.preventDefault()
    setBusy(true)
    setError(null)
    try {
      await login(form.username, form.password)
      navigate('/')
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  // Kontrollü form: input değerleri React state'inde tutulur
  const update = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  return (
    <div className="auth-page">
      <form className="card auth-card" onSubmit={handleSubmit}>
        <h1>♪ MuzikApp</h1>
        <p className="muted">Çalma listeleri oluştur, sanatçıları keşfet.</p>
        {error && <div className="alert error">{error}</div>}
        <label>Kullanıcı adı<input name="username" value={form.username} onChange={update} required autoFocus /></label>
        <label>Şifre<input name="password" type="password" value={form.password} onChange={update} required /></label>
        <button type="submit" disabled={busy}>{busy ? 'Giriş yapılıyor…' : 'Giriş yap'}</button>
        <p className="muted small">Hesabın yok mu? <Link to="/register">Kayıt ol</Link></p>
      </form>
    </div>
  )
}
