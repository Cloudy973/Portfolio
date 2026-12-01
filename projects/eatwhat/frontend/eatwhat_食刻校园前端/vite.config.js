import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// 后端地址：默认本机 8081，可用环境变量 BACKEND_ORIGIN 覆盖（例如后端跑在另一台机器上）
const backend = process.env.BACKEND_ORIGIN || 'http://127.0.0.1:8081'

// 开发(dev)和预览(preview)都把 /api 转发给 Spring Boot，
// 浏览器只认当前页面的域名，所以公网隧道/云服务器上不用再改前端代码。
const proxy = {
  '/api': { target: backend, changeOrigin: true },
}

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    host: true, // 同时监听局域网地址，方便同一 WiFi 下的手机调试
    // 通过隧道/反代访问时 Host 不是 localhost，不放开会被 Vite 拦成 403
    allowedHosts: true,
    proxy,
  },
  preview: {
    host: true, // 公网隧道要指向 0.0.0.0:4173
    port: 4173,
    strictPort: true,
    // Cloudflare 隧道传来的 Host 是 xxx.trycloudflare.com，必须允许，否则 403
    allowedHosts: true,
    proxy,
  },
})
