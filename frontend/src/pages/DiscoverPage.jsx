import { useEffect, useState } from 'react'
import { api } from '../api.js'
import PlaylistCard from '../components/PlaylistCard.jsx'

export default function DiscoverPage() {
  const [tab, setTab] = useState('popular')
  const [items, setItems] = useState([])
  const [error, setError] = useState(null)

  // tab state'i değiştikçe ilgili listeyi yükle (useEffect bağımlılık dizisi: [tab])
  useEffect(() => {
    const url = tab === 'popular' ? '/api/playlists/public' : '/api/playlists/liked'
    api.get(url).then(setItems).catch((e) => setError(e.message))
  }, [tab])

  return (
    <>
      <h1>Keşfet</h1>
      <div className="tabs">
        <button className={tab === 'popular' ? '' : 'ghost'} onClick={() => setTab('popular')}>Popüler listeler</button>
        <button className={tab === 'liked' ? '' : 'ghost'} onClick={() => setTab('liked')}>Beğendiklerim</button>
      </div>
      {error && <div className="alert error">{error}</div>}
      {items.length === 0
        ? <p className="muted">Burada henüz liste yok.</p>
        : <div className="grid">{items.map((p) => <PlaylistCard key={p.id} playlist={p} />)}</div>}
    </>
  )
}
