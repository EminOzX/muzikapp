import { useEffect, useState } from 'react'
import { api } from '../api.js'
import { useAuth } from '../context/AuthContext.jsx'
import { usePlayer } from '../context/PlayerContext.jsx'
import TrackRow from '../components/TrackRow.jsx'
import PlaylistCard from '../components/PlaylistCard.jsx'

export default function HomePage() {
  const { user } = useAuth()
  const { playList } = usePlayer()
  const [chart, setChart] = useState([])
  const [recommended, setRecommended] = useState([])
  const [error, setError] = useState(null)

  // Sayfa ilk açıldığında iki isteği paralel gönder (Promise.all)
  useEffect(() => {
    Promise.all([api.get('/api/deezer/chart?limit=15'), api.get('/api/playlists/recommended')])
      .then(([c, r]) => { setChart(c); setRecommended(r) })
      .catch((e) => setError(e.message))
  }, [])

  return (
    <>
      <h1>Merhaba, {user.username} 👋</h1>
      {error && <div className="alert error">{error}</div>}

      <section>
        <h2>Senin için önerilen listeler</h2>
        <p className="muted small">Takip ettiğin sanatçıların şarkılarını içeren listeler</p>
        {recommended.length === 0
          ? <p className="muted">Henüz öneri yok. Sanatçı takip et veya liste oluştur!</p>
          : <div className="grid">{recommended.map((p) => <PlaylistCard key={p.id} playlist={p} />)}</div>}
      </section>

      <section>
        <h2>Şu an popüler</h2>
        <div className="track-list">
          {chart.map((t, i) => (
            <TrackRow key={t.id} track={t} index={i} onPlay={() => playList(chart, i)} />
          ))}
        </div>
      </section>
    </>
  )
}
