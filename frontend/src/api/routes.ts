// src/api/routes.ts
import { apiClient } from './client'
import type { Route, RouteRequest, PageResponse } from '@/types/api'

export const routeApi = {
    getRoutes: (params?: { page?: number; size?: number }) =>
        apiClient.get<PageResponse<Route>>('/routes', { params }),

    getRoute: (id: number) =>
        apiClient.get<Route>(`/routes/${id}`),

    createRoute: (data: RouteRequest) =>
        apiClient.post<Route>('/routes', data),

    updateRoute: (id: number, data: RouteRequest) =>
        apiClient.put<Route>(`/routes/${id}`, data),

    deleteRoute: (id: number) =>
        apiClient.delete(`/routes/${id}`),

    searchRoutes: (query: string) =>
        apiClient.get<Route[]>('/routes/search', { params: { query } }),

    getPopularRoutes: () =>
        apiClient.get<Route[]>('/routes/popular'),

    checkRouteExists: (originId: number, destinationId: number, viaAirports?: number[]) =>
        apiClient.get<boolean>('/routes/exists', {
            params: {
                originId,
                destinationId,
                viaAirports: viaAirports?.join(',')
            }
        }),

    getDirectRoutes: () =>
        apiClient.get<Route[]>('/routes/direct'),

    getConnectingRoutes: () =>
        apiClient.get<Route[]>('/routes/connecting'),

    getRoutesBetweenAirports: (originId: number, destinationId: number) =>
        apiClient.get<Route[]>('/routes/between-airports', {
            params: { originId, destinationId }
        }),
}