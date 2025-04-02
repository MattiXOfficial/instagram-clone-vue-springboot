import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from "path";

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '^/images': {
        target: 'http://localhost:8181' // Spring boot backend address
      }
    },
  },
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "src"), // Assure-toi que "src" est bien le bon chemin
    },
  },
  build: {
    outDir: 'target/dist',
    assetsDir: 'static'
  }
})
