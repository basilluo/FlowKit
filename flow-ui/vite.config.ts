import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig(({ mode }) => ({
  plugins: [vue()],
  // 开发模式使用根路径，生产模式使用相对路径（支持任意上下文路径）
  base: mode === 'development' ? '/' : './',
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    emptyOutDir: true,
  },
  server: {
    port: 3000,
    proxy: {
      '/flow': {
        target: 'http://localhost:8080/flow',
        changeOrigin: true,
      },
    },
  },
}))
