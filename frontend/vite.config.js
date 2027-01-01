import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    allowedHosts: ['.trycloudflare.com'],
    proxy: {
      '/payments': 'http://localhost:8080',
      '/results': 'http://localhost:8080',
    },
  },
})