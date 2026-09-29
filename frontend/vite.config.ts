import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
    plugins: [vue()],
    resolve: {
        alias: {
            '@': resolve(__dirname, 'src')
        }
    },
    server: {
        proxy: {
            '/api/v1/airports': {
                target: 'http://localhost:8081',
                changeOrigin: true
            },
            '/api/v1/airlines': {
                target: 'http://localhost:8081',
                changeOrigin: true
            },
            '/api/v1/aircraft': {
                target: 'http://localhost:8081',
                changeOrigin: true
            },
            '/api/v1/auth': {
                target: 'http://localhost:8081',
                changeOrigin: true
            },
            '/api/v1/users': {
                target: 'http://localhost:8081',
                changeOrigin: true
            },
            '/api/v1/routes': {
                target: 'http://localhost:8082',
                changeOrigin: true
            },
            '/api/v1/flights': {
                target: 'http://localhost:8082',
                changeOrigin: true
            },
            '/api/v1/excel': {
                target: 'http://localhost:8082',
                changeOrigin: true
            }
        }
    }
})