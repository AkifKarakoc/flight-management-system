// stores/auth.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import type { UserInfo } from '@/types/api'

export const useAuthStore = defineStore('auth', () => {
    const token = ref<string | null>(localStorage.getItem('token'))
    const user = ref<UserInfo | null>(
        localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')!) : null
    )
    const loading = ref(false)

    const isAuthenticated = computed(() => !!token.value)

    const login = async (username: string, password: string) => {
        loading.value = true
        try {
            const { data } = await authApi.login({ username, password })

            token.value = data.accessToken
            user.value = data.user

            localStorage.setItem('token', data.accessToken)
            localStorage.setItem('user', JSON.stringify(data.user))

            return true
        } catch (error) {
            console.error('Login failed:', error)
            return false
        } finally {
            loading.value = false
        }
    }

    const logout = () => {
        token.value = null
        user.value = null
        localStorage.removeItem('token')
        localStorage.removeItem('user')
    }

    const validateToken = async () => {
        if (!token.value) return false

        try {
            await authApi.validate()
            return true
        } catch {
            logout()
            return false
        }
    }

    return {
        token,
        user,
        loading,
        isAuthenticated,
        login,
        logout,
        validateToken
    }
})