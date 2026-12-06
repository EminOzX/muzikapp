import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import ArtistCard from '../components/ArtistCard.jsx'

export default function FollowingPage() {
  const [follows, setFollows] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    api.get('/api/follows').then(setFollows).catch((e) => setError(e.message))
  }, [])

  return (
    <>
      <h1>Takip ettiğim sanatçılar</h1>
      {error && <div className="alert error">{error}</div>}
      {follows?.length === 0 && (
        <p className="muted">Henüz kimseyi takip etmiyorsun. <Link to="/search">Sanatçı ara</Link></p>
      )}
      <div className="grid">
        {follows?.map((f) => (
          <ArtistCard key={f.deezerArtistId} id={f.deezerArtistId} name={f.artistName} picture={f.pictureUrl}
                      subtitle={`${new Date(f.followedAt).toLocaleDateString('tr-TR')} tarihinden beri`} />
        ))}
      </div>
    </>
  )
}
