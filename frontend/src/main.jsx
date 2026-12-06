import React from 'react'
import ReactDOM from 'react-dom/client'
import { HashRouter } from 'react-router-dom'
import App from './App.jsx'
import { AuthProvider } from './context/AuthContext.jsx'
import { PlayerProvider } from './context/PlayerContext.jsx'
import './styles.css'

// HashRouter: adresler /app/#/sayfa biçimindedir. Sayfa yenilendiğinde istek her zaman
// /app/ adresine gittiği için sunucuda ek yönlendirme ayarı gerekmez.
ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <HashRouter>
      <AuthProvider>
        <PlayerProvider>
          <App />
        </PlayerProvider>
      </AuthProvider>
    </HashRouter>
  </React.StrictMode>,
)
