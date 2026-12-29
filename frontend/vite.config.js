import process from 'node:process'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

export default defineConfig({
  plugins: [react()],
  server: {
    // Encaminha /api para o back-end. Para o navegador, tudo vem do mesmo endereço,
    // então não é preciso configurar CORS.
    proxy: {
      '/api': process.env.API_URL ?? 'http://localhost:8080',
    },
  },
  test: {
    environment: 'jsdom',
    setupFiles: './src/test/setup.js',
    unstubGlobals: true,
    testTimeout: 15000,
  },
})
