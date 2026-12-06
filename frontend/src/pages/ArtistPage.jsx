import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { api } from '../api.js'
import { usePlayer } from '../context/PlayerContext.jsx'
import TrackRow from '../components/TrackRow.jsx'
import ArtistCard from '../components/ArtistCard.jsx'

export default function ArtistPage() {
  const { id } = useParams()
  const { playList } = usePlayer()
  const [data, setData] = useState(null)
  const [following, setFollowing] = useState(false)
  const [error, setError] = useState(null)

  // id değiştiğinde (benzer sanatçıya tıklanınca) veriyi yeniden yükle
  useEffect(() => {
    setData(null)
    setError(null)
    Promise.all([api.get(`/api/deezer/artists/${id}`), api.get('/api/follows')])
      .then(([detail, follows]) => {
        setData(detail)
        setFollowing(follows.some((f) => String(f.deezerArtistId) === id))
      })
      .catch((e) => setError(e.message))
  }, [id])

  async function toggleFollow() {
    try {
      if (following) await api.del(`/api/follows/${id}`)
      else await api.post('/api/follows', { deezerArtistId: Number(id) })
      setFollowing(!following)
    } catch (e) {
      setError(e.message)
    }
  }

  if (error) return <div className="alert error">{error}</div>
  if (!data) return <p className="muted">Yükleniyor…</p>

  const { artist, topTracks, related } = data
  return (
    <>
      <header className="hero">
        {artist.picture && <img src={artist.picture} alt="" className="round" />}
        <div>
          <p className="muted small">Sanatçı</p>
          <h1>{artist.name}</h1>
          <p className="muted">{artist.fans.toLocaleString('tr-TR')} hayran · {artist.albums} albüm</p>
          <div className="row">
            <button onClick={() => playList(topTracks, 0)} disabled={!topTracks.length}>▶ Çal</button>
            <button className={following ? 'ghost' : ''} onClick={toggleFollow}>
              {following ? 'Takibi bırak' : '+ Takip et'}
            </button>
          </div>
        </div>
      </header>

      <section>
        <h2>Popüler şarkılar</h2>
        <div className="track-list">
          {topTracks.map((t, i) => <TrackRow key={t.id} track={t} index={i} onPlay={() => playList(topTracks, i)} />)}
        </div>
      </section>

      {related.length > 0 && (
        <section>
          <h2>Benzer sanatçılar</h2>
          <div className="grid">
            {related.map((a) => <ArtistCard key={a.id} id={a.id} name={a.name} picture={a.picture} />)}
          </div>
        </section>
      )}
    </>
  )
}
