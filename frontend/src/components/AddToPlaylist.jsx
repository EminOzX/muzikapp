import { useState } from 'react'
import { api } from '../api.js'

// Bir şarkıyı kullanıcının listelerinden birine ekleyen açılır menü.
export default function AddToPlaylist({ deezerTrackId }) {
  const [open, setOpen] = useState(false)
  const [playlists, setPlaylists] = useState(null)
  const [msg, setMsg] = useState(null)

  async function toggle() {
    setMsg(null)
    if (!open && playlists === null) {
      setPlaylists(await api.get('/api/playlists/mine'))
    }
    setOpen(!open)
  }

  async function add(playlist) {
    try {
      await api.post(`/api/playlists/${playlist.id}/tracks`, { deezerTrackId })
      setMsg(`"${playlist.name}" listesine eklendi`)
    } catch (e) {
      setMsg(e.message)
    }
    setOpen(false)
  }

  return (
    <div className="dropdown">
      <button className="ghost small" onClick={toggle} title="Listeye ekle">＋ Liste</button>
      {open && (
        <div className="dropdown-menu">
          {playlists?.length === 0 && <span className="muted small">Önce bir liste oluşturun</span>}
          {playlists?.map((p) => (
            <button key={p.id} className="dropdown-item" onClick={() => add(p)}>{p.name}</button>
          ))}
        </div>
      )}
      {msg && <span className="muted small toast">{msg}</span>}
    </div>
  )
}
