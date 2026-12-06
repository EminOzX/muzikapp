import { Link } from 'react-router-dom'

export default function PlaylistCard({ playlist }) {
  return (
    <Link to={`/playlists/${playlist.id}`} className="card playlist-card">
      {playlist.coverUrl ? <img src={playlist.coverUrl} alt="" /> : <div className="img-placeholder big">♪</div>}
      <strong>{playlist.name}</strong>
      <span className="muted small">
        {playlist.mine ? 'Sizin' : `@${playlist.ownerUsername}`} · {playlist.trackCount} şarkı · ♥ {playlist.likeCount}
        {!playlist.publicList && ' · Gizli'}
      </span>
    </Link>
  )
}
