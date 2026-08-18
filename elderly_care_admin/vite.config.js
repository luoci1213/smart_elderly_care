import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 8081,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path,
        timeout: 60000,
        configure: (proxy) => {
          proxy.on('error', (err) => console.error('proxy error', err))
          proxy.on('proxyReq', (proxyReq, req) => {
            if (req.headers['content-length'] && Number(req.headers['content-length']) > 10 * 1024 * 1024) {
              // 大文件上传不设超时
              proxyReq.setTimeout(0)
              proxyReq.on('timeout', () => {})
            }
          })
        }
      },
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => '/api' + path
      }
    }
  }
})
