import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    // Forward API calls to Spring Boot, so the browser sees one origin (no CORS needed)
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
