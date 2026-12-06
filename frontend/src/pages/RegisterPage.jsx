import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function RegisterPage() {
  const { user, register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ username: '', email: '', password: '', password2: '' })
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  if (user) return <Navigate to="/" replace />

  async function handleSubmit(e) {
    e.preventDefault()
    if (form.password !== form.password2) {
      setError('Şifreler eşleşmiyor')
      return
    }
    setBusy(true)
    setError(null)
    try {
      await register({ username: form.username, email: form.email, password: form.password })
      navigate('/')
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  const update = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  return (
    <div className="auth-page">
      <form className="card auth-card" onSubmit={handleSubmit}>
        <h1>Kayıt ol</h1>
        {error && <div className="alert error">{error}</div>}
        <label>Kullanıcı adı<input name="username" value={form.username} onChange={update} required minLength={3} /></label>
        <label>E-posta<input name="email" type="email" value={form.email} onChange={update} required /></label>
        <label>Şifre<input name="password" type="password" value={form.password} onChange={update} required minLength={6} /></label>
        <label>Şifre (tekrar)<input name="password2" type="password" value={form.password2} onChange={update} required /></label>
        <button type="submit" disabled={busy}>{busy ? 'Kaydediliyor…' : 'Kayıt ol'}</button>
        <p className="muted small">Zaten hesabın var mı? <Link to="/login">Giriş yap</Link></p>
      </form>
    </div>
  )
}
