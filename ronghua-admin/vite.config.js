import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// day3：默认代理到网关 9999；可用 VITE_API_TARGET 覆盖（如直连 9000 排障）
const apiTarget = process.env.VITE_API_TARGET || 'http://127.0.0.1:9999'

export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0',
    port: Number(process.env.VITE_PORT || 5173),
    proxy: {
      '/api': {
        target: apiTarget,
        changeOrigin: true
      }
    }
  }
})
