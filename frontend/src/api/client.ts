// api/client.ts
import axios from 'axios'
import { ElMessage } from 'element-plus'

const apiClient = axios.create({
    baseURL: '/api/v1',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json',
    },
})

// Request interceptor for auth
apiClient.interceptors.request.use((config) => {
    const token = localStorage.getItem('token')
    if (token) {
        config.headers.Authorization = `Bearer ${token}`
    }
    return config
})

// Response interceptor for errors
apiClient.interceptors.response.use(
    (response) => response,
    async (error) => {
        const status = error.response?.status
        const url: string | undefined = error.config?.url

        if (status === 401 && url && !url.includes('/auth/login')) {
            const { useAuthStore } = await import('@/stores/auth')
            useAuthStore().logout()
            ElMessage.error('Your session has expired, please log in again')

            const { default: router } = await import('@/router')
            if (router.currentRoute.value.path !== '/login') {
                router.push('/login')
            }
        } else if (status === 403) {
            ElMessage.error('You do not have permission to perform this action')
        }

        return Promise.reject(error)
    }
)

export { apiClient }
