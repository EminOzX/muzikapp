import { Link } from 'react-router-dom'
import { formatDuration } from '../api.js'
import { usePlayer } from '../context/PlayerContext.jsx'
import AddToPlaylist from './AddToPlaylist.jsx'

// Hem Deezer arama sonuçlarını (id, cover, artistId, duration) hem de listedeki
// şarkıları (deezerId, coverUrl, deezerArtistId, durationSec) gösterebilen satır.
export default function TrackRow({ track, index, onPlay, actions, showAdd = true }) {
  const { isCurrent, playing } = usePlayer()
  const deezerId = track.deezerId ?? track.id
  const cover = track.cover ?? track.coverUrl
  const artistId = track.artistId ?? track.deezerArtistId
  const active = isCurrent(track)

  return (
    <div className={`track-row ${active ? 'active' : ''}`}>
      <button className="play-btn" onClick={onPlay} aria-label="Çal">
        {active && playing ? '♫' : index !== undefined ? index + 1 : '▶'}
      </button>
      {cover ? <img src={cover} alt="" /> : <div className="img-placeholder" />}
      <div className="track-info">
        <span className="title">{track.title}</span>
        <span className="muted small">
          {artistId ? <Link to={`/artists/${artistId}`}>{track.artistName}</Link> : track.artistName}
          {track.albumTitle && ` · ${track.albumTitle}`}
        </span>
      </div>
      <span className="muted small">{formatDuration(track.duration ?? track.durationSec)}</span>
      {showAdd && <AddToPlaylist deezerTrackId={deezerId} />}
      {actions}
    </div>
  )
}
