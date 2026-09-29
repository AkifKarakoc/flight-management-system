// stores/auth.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import { getErrorMessage } from '@/utils/error'
import type { UserInfo } from '@/types/api'

export const useAuthStore = defineStore('auth', () => {
    const token = ref<string | null>(localStorage.getItem('token'))
    const user = ref<UserInfo | null>(
        localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')!) : null
    )
    const loading = ref(false)

    const isAuthenticated = computed(() => !!token.value)

    const login = async (username: string, password: string): Promise<{ success: boolean; message?: string }> => {
        loading.value = true
        try {
            const { data } = await authApi.login({ username, password })

            token.value = data.accessToken
            user.value = data.user

            localStorage.setItem('token', data.accessToken)
            localStorage.setItem('user', JSON.stringify(data.user))

            return { success: true }
        } catch (error) {
            console.error('Login failed:', error)
            return { success: false, message: getErrorMessage(error, 'Invalid username or password') }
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

    const lastValidatedAt = ref(0)
    const VALIDATION_TTL_MS = 60_000

    const validateToken = async () => {
        if (!token.value) return false

        if (Date.now() - lastValidatedAt.value < VALIDATION_TTL_MS) {
            return true
        }

        try {
            const { data } = await authApi.validate()
            const valid = data === true
            lastValidatedAt.value = Date.now()
            if (!valid) logout()
            return valid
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