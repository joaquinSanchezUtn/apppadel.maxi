import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/health': 'http://localhost:8080',
      '/v3': 'http://localhost:8080',
      '/complejos': 'http://localhost:8080',
    },
  },
})
