import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import { usePlayer } from '../context/PlayerContext.jsx'
import TrackRow from '../components/TrackRow.jsx'
import ArtistCard from '../components/ArtistCard.jsx'

export default function SearchPage() {
  // Arama terimi adres çubuğunda tutulur (?q=...), böylece geri tuşu ve yenileme çalışır
  const [params, setParams] = useSearchParams()
  const q = params.get('q') || ''
  const [input, setInput] = useState(q)
  const [tracks, setTracks] = useState([])
  const [artists, setArtists] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const { playList } = usePlayer()

  useEffect(() => {
    if (!q) return
    setLoading(true)
    setError(null)
    const enc = encodeURIComponent(q)
    Promise.all([api.get(`/api/deezer/search?q=${enc}`), api.get(`/api/deezer/search/artists?q=${enc}&limit=6`)])
      .then(([t, a]) => { setTracks(t); setArtists(a) })
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false))
  }, [q])

  function handleSubmit(e) {
    e.preventDefault()
    if (input.trim()) setParams({ q: input.trim() })
  }

  return (
    <>
      <h1>Ara</h1>
      <form className="search-bar" onSubmit={handleSubmit}>
        <input value={input} onChange={(e) => setInput(e.target.value)}
               placeholder="Şarkı, sanatçı veya albüm ara…" autoFocus />
        <button type="submit">Ara</button>
      </form>
      {error && <div className="alert error">{error}</div>}
      {loading && <p className="muted">Aranıyor…</p>}

      {!loading && artists.length > 0 && (
        <section>
          <h2>Sanatçılar</h2>
          <div className="grid">
            {artists.map((a) => (
              <ArtistCard key={a.id} id={a.id} name={a.name} picture={a.picture}
                          subtitle={`${a.fans.toLocaleString('tr-TR')} hayran`} />
            ))}
          </div>
        </section>
      )}

      {!loading && tracks.length > 0 && (
        <section>
          <h2>Şarkılar</h2>
          <div className="track-list">
            {tracks.map((t, i) => <TrackRow key={t.id} track={t} onPlay={() => playList(tracks, i)} />)}
          </div>
        </section>
      )}
      {!loading && q && tracks.length === 0 && !error && <p className="muted">Sonuç bulunamadı.</p>}
    </>
  )
}
