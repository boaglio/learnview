import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  // the API only accepts browser requests from port 8080 (CORS)
  server: { port: 8080, strictPort: true },
  preview: { port: 8080, strictPort: true }
})
