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
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  server: {
    port: 3000,
    proxy: {
      //设备管理相关的接口，在8089端口运行的后端服务
      '/api/manage': {
        target: 'http://localhost:8089',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/manage/, '/api')
      },
      //登录注册相关的接口，在8081端口运行的后端服务
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true
      }
      
    }
  }
})
