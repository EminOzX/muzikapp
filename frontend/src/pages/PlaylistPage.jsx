import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { api } from '../api.js'
import { usePlayer } from '../context/PlayerContext.jsx'
import TrackRow from '../components/TrackRow.jsx'

export default function PlaylistPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { playList } = usePlayer()
  const [playlist, setPlaylist] = useState(null)
  const [editing, setEditing] = useState(false)
  const [form, setForm] = useState(null)
  const [error, setError] = useState(null)
  const [copied, setCopied] = useState(false)

  // READ
  useEffect(() => {
    api.get(`/api/playlists/${id}`).then(setPlaylist).catch((e) => setError(e.message))
  }, [id])

  function startEdit() {
    setForm({ name: playlist.name, description: playlist.description || '', publicList: playlist.publicList })
    setEditing(true)
  }

  // UPDATE
  async function saveEdit(e) {
    e.preventDefault()
    try {
      setPlaylist(await api.put(`/api/playlists/${id}`, form))
      setEditing(false)
    } catch (err) {
      setError(err.message)
    }
  }

  // DELETE
  async function handleDelete() {
    if (!confirm(`"${playlist.name}" listesi silinsin mi?`)) return
    await api.del(`/api/playlists/${id}`)
    navigate('/playlists')
  }

  async function removeTrack(trackId) {
    try {
      setPlaylist(await api.del(`/api/playlists/${id}/tracks/${trackId}`))
    } catch (err) {
      setError(err.message)
    }
  }

  async function toggleLike() {
    const updated = playlist.likedByMe
      ? await api.del(`/api/playlists/${id}/like`)
      : await api.post(`/api/playlists/${id}/like`)
    setPlaylist({ ...playlist, likeCount: updated.likeCount, likedByMe: updated.likedByMe })
  }

  async function copyShareLink() {
    await navigator.clipboard.writeText(`${window.location.origin}/share/playlists/${id}`)
    setCopied(true)
    setTimeout(() => setCopied(false), 2000)
  }

  if (error && !playlist) return <div className="alert error">{error}</div>
  if (!playlist) return <p className="muted">Yükleniyor…</p>

  return (
    <>
      <header className="hero">
        {playlist.coverUrl ? <img src={playlist.coverUrl} alt="" /> : <div className="img-placeholder hero-img">♪</div>}
        <div>
          <p className="muted small">{playlist.publicList ? 'Herkese açık liste' : 'Gizli liste'}</p>
          <h1>{playlist.name}</h1>
          {playlist.description && <p>{playlist.description}</p>}
          <p className="muted small">
            @{playlist.ownerUsername} · {playlist.trackCount} şarkı · ♥ {playlist.likeCount}
          </p>
          <div className="row">
            <button onClick={() => playList(playlist.tracks, 0)} disabled={!playlist.tracks.length}>▶ Çal</button>
            {!playlist.mine && (
              <button className={playlist.likedByMe ? '' : 'ghost'} onClick={toggleLike}>
                {playlist.likedByMe ? '♥ Beğenildi' : '♡ Beğen'}
              </button>
            )}
            {playlist.publicList && (
              <button className="ghost" onClick={copyShareLink}>{copied ? 'Kopyalandı ✓' : 'Paylaşım bağlantısı'}</button>
            )}
            {playlist.mine && <button className="ghost" onClick={startEdit}>Düzenle</button>}
            {playlist.mine && <button className="danger" onClick={handleDelete}>Sil</button>}
          </div>
        </div>
      </header>

      {error && <div className="alert error">{error}</div>}

      {editing && (
        <form className="card form" onSubmit={saveEdit}>
          <label>Liste adı
            <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required maxLength={100} />
          </label>
          <label>Açıklama
            <textarea value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} maxLength={500} />
          </label>
          <label className="check">
            <input type="checkbox" checked={form.publicList}
                   onChange={(e) => setForm({ ...form, publicList: e.target.checked })} />
            Herkese açık
          </label>
          <div className="row">
            <button type="submit">Kaydet</button>
            <button type="button" className="ghost" onClick={() => setEditing(false)}>Vazgeç</button>
          </div>
        </form>
      )}

      {playlist.tracks.length === 0
        ? <p className="muted">Bu listede henüz şarkı yok. <b>Ara</b> sayfasından şarkı ekleyebilirsin.</p>
        : (
          <div className="track-list">
            {playlist.tracks.map((t, i) => (
              <TrackRow key={t.trackId} track={t} index={i} showAdd={!playlist.mine}
                        onPlay={() => playList(playlist.tracks, i)}
                        actions={playlist.mine && (
                          <button className="ghost small" onClick={() => removeTrack(t.trackId)} title="Listeden çıkar">✕</button>
                        )} />
            ))}
          </div>
        )}
    </>
  )
}
