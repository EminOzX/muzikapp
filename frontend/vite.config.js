import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Geliştirme: `npm run dev` -> http://localhost:5173/app/
//   /api, /login, /admin gibi istekler proxy ile Spring Boot'a (8080) iletilir;
//   tarayıcı açısından her şey aynı adresten geldiği için oturum çerezi sorunsuz çalışır.
// Üretim: `npm run build` -> çıktı doğrudan Spring Boot'un static/app klasörüne yazılır.
export default defineConfig({
  plugins: [react()],
  base: '/app/',
  build: {
    outDir: '../backend/src/main/resources/static/app',
    emptyOutDir: true,
  },
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/share': 'http://localhost:8080',
      '/admin': 'http://localhost:8080',
      '/login': 'http://localhost:8080',
      '/logout': 'http://localhost:8080',
      '/css': 'http://localhost:8080',
    },
  },
})
