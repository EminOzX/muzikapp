import { createContext, useCallback, useContext, useEffect, useRef, useState } from 'react'
import { api } from '../api.js'

// Tüm sayfalarda ortak kullanılan 30 saniyelik önizleme oynatıcısı.
// useRef: <audio> elemanına doğrudan erişmek için (yeniden render tetiklemez).
const PlayerContext = createContext(null)

// Bir şarkı nesnesinin Deezer id'sini döner (arama sonucu: id, listedeki şarkı: deezerId)
const deezerIdOf = (t) => t.deezerId ?? t.id

export function PlayerProvider({ children }) {
  const audioRef = useRef(null)
  const [queue, setQueue] = useState([])
  const [index, setIndex] = useState(-1)
  const [playing, setPlaying] = useState(false)
  const [error, setError] = useState(null)

  const current = index >= 0 ? queue[index] : null

  // Çalınacak şarkı değiştiğinde güncel önizleme adresini Deezer'dan alıp çal.
  // (Deezer önizleme adresleri süreli olduğu için veritabanındaki adres kullanılmaz.)
  useEffect(() => {
    if (!current) return
    let cancelled = false
    setError(null)
    api.get(`/api/deezer/tracks/${deezerIdOf(current)}`)
      .then((fresh) => {
        if (cancelled) return
        if (!fresh.preview) throw new Error('Bu şarkının önizlemesi yok')
        audioRef.current.src = fresh.preview
        return audioRef.current.play()
      })
      .catch((e) => !cancelled && setError(e.message))
    return () => { cancelled = true }
  }, [current])

  const playList = useCallback((tracks, startIndex = 0) => {
    setQueue(tracks)
    setIndex(startIndex)
  }, [])

  const playTrack = useCallback((track) => playList([track], 0), [playList])

  const toggle = useCallback(() => {
    const a = audioRef.current
    if (!a?.src) return
    a.paused ? a.play() : a.pause()
  }, [])

  const next = useCallback(() => {
    setIndex((i) => (i + 1 < queue.length ? i + 1 : i))
  }, [queue.length])

  const prev = useCallback(() => setIndex((i) => (i > 0 ? i - 1 : i)), [])

  const isCurrent = useCallback((t) => current && deezerIdOf(current) === deezerIdOf(t), [current])

  return (
    <PlayerContext.Provider value={{ current, playing, error, playTrack, playList, toggle, next, prev, isCurrent }}>
      {children}
      <audio
        ref={audioRef}
        onPlay={() => setPlaying(true)}
        onPause={() => setPlaying(false)}
        onEnded={() => (index + 1 < queue.length ? next() : setPlaying(false))}
      />
    </PlayerContext.Provider>
  )
}

export function usePlayer() {
  return useContext(PlayerContext)
}
