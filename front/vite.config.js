import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  // "npm run build" genera front/dist, que es lo que publica Apache
  server: { proxy: { '/productos': 'http://localhost:8080' } },
})
