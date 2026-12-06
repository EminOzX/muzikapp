import { usePlayer } from '../context/PlayerContext.jsx'

export default function Player() {
  const { current, playing, error, toggle, next, prev } = usePlayer()
  if (!current) return null
  const cover = current.cover ?? current.coverUrl
  return (
    <footer className="player">
      {cover && <img src={cover} alt="" />}
      <div className="player-info">
        <strong>{current.title}</strong>
        <span className="muted small">{current.artistName}</span>
        {error && <span className="error small">{error}</span>}
      </div>
      <div className="player-controls">
        <button className="ghost" onClick={prev} aria-label="Önceki">⏮</button>
        <button onClick={toggle} aria-label={playing ? 'Duraklat' : 'Çal'}>{playing ? '⏸' : '▶'}</button>
        <button className="ghost" onClick={next} aria-label="Sonraki">⏭</button>
      </div>
      <span className="muted small">30 sn önizleme · Deezer</span>
    </footer>
  )
}
