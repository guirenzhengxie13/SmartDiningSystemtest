import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// 从环境变量获取后端地址，如果没有则使用开发环境的默认值
const backendUrl = process.env.VITE_BACKEND_URL || 'http://localhost:8080'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    }
  },
  server: {
    proxy: {
      '/api': {
        target: backendUrl,
        changeOrigin: true,
        secure: false, // 允许无效证书，支持凭证传递
        // *** 关键设置：禁用 Vite 代理的缓冲 ***
        ws: true, // 通常用于 WebSocket，但对流式传输有帮助
        headers: {
            // 确保不发送可能引起缓冲的头
            'Connection': 'keep-alive'
        }
      },
      '/chat': {
        target: backendUrl,
        changeOrigin: true,
        secure: false,
        ws: true, // 聊天功能需要WebSocket支持
        headers: {
            'Connection': 'keep-alive'
        }
      },
      '/images': {
        target: backendUrl,
        changeOrigin: true,
        secure: false
      }
    }
  }
})