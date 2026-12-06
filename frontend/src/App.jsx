import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './context/AuthContext.jsx'
import Navbar from './components/Navbar.jsx'
import Player from './components/Player.jsx'
import LoginPage from './pages/LoginPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import HomePage from './pages/HomePage.jsx'
import SearchPage from './pages/SearchPage.jsx'
import ArtistPage from './pages/ArtistPage.jsx'
import MyPlaylistsPage from './pages/MyPlaylistsPage.jsx'
import PlaylistPage from './pages/PlaylistPage.jsx'
import DiscoverPage from './pages/DiscoverPage.jsx'
import FollowingPage from './pages/FollowingPage.jsx'

// Giriş yapmamış kullanıcıyı giriş sayfasına yönlendiren koruma bileşeni.
// Asıl güvenlik backend'dedir; bu yalnızca kullanıcı deneyimi içindir.
function Protected({ children }) {
  const { user, loading } = useAuth()
  if (loading) return <p className="muted center-text">Yükleniyor…</p>
  return user ? children : <Navigate to="/login" replace />
}

export default function App() {
  const { user } = useAuth()
  return (
    <div className="layout">
      {user && <Navbar />}
      <main className="content">
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/" element={<Protected><HomePage /></Protected>} />
          <Route path="/search" element={<Protected><SearchPage /></Protected>} />
          <Route path="/artists/:id" element={<Protected><ArtistPage /></Protected>} />
          <Route path="/playlists" element={<Protected><MyPlaylistsPage /></Protected>} />
          <Route path="/playlists/:id" element={<Protected><PlaylistPage /></Protected>} />
          <Route path="/discover" element={<Protected><DiscoverPage /></Protected>} />
          <Route path="/following" element={<Protected><FollowingPage /></Protected>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
      {user && <Player />}
    </div>
  )
}
