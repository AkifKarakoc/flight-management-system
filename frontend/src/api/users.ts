// src/api/users.ts
import { apiClient } from './client'
import type { User, UserRequest } from '@/types/api'

export const usersApi = {
    getAll: () =>
        apiClient.get<User[]>('/users'),

    getById: (id: number) =>
        apiClient.get<User>(`/users/${id}`),

    create: (data: UserRequest) =>
        apiClient.post<User>('/users', data),

    update: (id: number, data: UserRequest) =>
        apiClient.put<User>(`/users/${id}`, data),

    deactivate: (id: number) =>
        apiClient.patch(`/users/${id}/deactivate`),

    delete: (id: number) =>
        apiClient.delete(`/users/${id}`),
}
