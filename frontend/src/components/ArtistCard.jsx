import { Link } from 'react-router-dom'

export default function ArtistCard({ id, name, picture, subtitle }) {
  return (
    <Link to={`/artists/${id}`} className="card artist-card">
      {picture ? <img src={picture} alt="" /> : <div className="img-placeholder round" />}
      <strong>{name}</strong>
      {subtitle && <span className="muted small">{subtitle}</span>}
    </Link>
  )
}
