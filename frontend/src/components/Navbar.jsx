import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  async function handleLogout() {
    await logout()
    navigate('/login')
  }

  return (
    <aside className="sidebar">
      <div className="brand">♪ MuzikApp</div>
      <nav>
        <NavLink to="/" end>Ana sayfa</NavLink>
        <NavLink to="/search">Ara</NavLink>
        <NavLink to="/playlists">Listelerim</NavLink>
        <NavLink to="/discover">Keşfet</NavLink>
        <NavLink to="/following">Takip ettiklerim</NavLink>
        {/* Yönetici paneli Thymeleaf ile sunucu tarafında oluşturulur, normal bağlantıdır */}
        {user.role === 'ADMIN' && <a href="/admin">Yönetici paneli ↗</a>}
      </nav>
      <div className="sidebar-footer">
        <span className="muted small">@{user.username}</span>
        <button className="ghost small" onClick={handleLogout}>Çıkış</button>
      </div>
    </aside>
  )
}
