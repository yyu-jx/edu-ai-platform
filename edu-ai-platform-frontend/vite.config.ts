import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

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
    /*
     * 开发代理：将 /api 请求转发到 Spring Boot 后端 (localhost:8080)
     * 例如：fetch('/api/study/overview?userId=1')
     *   → http://localhost:8080/study/overview?userId=1
     */
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
      // 课件生成进度 WebSocket（后端 @ServerEndpoint /course/preparing/preview/{id}）
      '/course/preparing/preview': {
        target: 'ws://localhost:8080',
        ws: true,
      },
    },
  },
})
