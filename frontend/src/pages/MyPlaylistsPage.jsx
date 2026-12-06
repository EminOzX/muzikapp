import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import PlaylistCard from '../components/PlaylistCard.jsx'

export default function MyPlaylistsPage() {
  const navigate = useNavigate()
  const [playlists, setPlaylists] = useState([])
  const [form, setForm] = useState({ name: '', description: '', publicList: true })
  const [showForm, setShowForm] = useState(false)
  const [error, setError] = useState(null)

  useEffect(() => {
    api.get('/api/playlists/mine').then(setPlaylists).catch((e) => setError(e.message))
  }, [])

  // CREATE: yeni liste oluşturup detay sayfasına git
  async function handleCreate(e) {
    e.preventDefault()
    try {
      const created = await api.post('/api/playlists', form)
      navigate(`/playlists/${created.id}`)
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <>
      <div className="row between">
        <h1>Listelerim</h1>
        <button onClick={() => setShowForm(!showForm)}>{showForm ? 'Vazgeç' : '+ Yeni liste'}</button>
      </div>
      {error && <div className="alert error">{error}</div>}

      {showForm && (
        <form className="card form" onSubmit={handleCreate}>
          <label>Liste adı
            <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required maxLength={100} />
          </label>
          <label>Açıklama
            <textarea value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} maxLength={500} />
          </label>
          <label className="check">
            <input type="checkbox" checked={form.publicList}
                   onChange={(e) => setForm({ ...form, publicList: e.target.checked })} />
            Herkese açık (diğer kullanıcılar görebilir ve beğenebilir)
          </label>
          <button type="submit">Oluştur</button>
        </form>
      )}

      {playlists.length === 0
        ? <p className="muted">Henüz bir çalma listen yok.</p>
        : <div className="grid">{playlists.map((p) => <PlaylistCard key={p.id} playlist={p} />)}</div>}
    </>
  )
}
