import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

const apiTarget = process.env.VITE_API_TARGET || 'http://127.0.0.1:9999'

export default defineConfig({
  base: '/',
  plugins: [vue()],
  server: {
    host: '0.0.0.0',
    port: Number(process.env.VITE_PORT || 5178),
    proxy: {
      // 企业控制台接口：只代理 /crm/api，页面路由 /** 仍由 Vite 处理
      '/console/api': {
        target: apiTarget,
        changeOrigin: true
      },
      // 登录 / SSO / refresh / logout 仍走平台认证接口
      '/api': {
        target: apiTarget,
        changeOrigin: true
      }
    }
  }
})
