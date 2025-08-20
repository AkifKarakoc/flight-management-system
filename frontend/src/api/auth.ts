// src/api/auth.ts
import { apiClient } from './client'
import type { LoginRequest, AuthenticationResponse } from '@/types/api'

export const authApi = {
    login: (data: LoginRequest) =>
        apiClient.post<AuthenticationResponse>('/auth/login', data),

    validate: () => {
        const token = localStorage.getItem('token')
        return apiClient.post('/auth/validate', null, {
            params: { token }
        })
    },

    refresh: () =>
        apiClient.post<AuthenticationResponse>('/auth/refresh'),
}