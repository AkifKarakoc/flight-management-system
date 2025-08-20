// src/api/dashboard.ts
import { apiClient } from './client'
import type { PageResponse, Flight } from '@/types/api'

export const dashboardApi = {
    // Get recent flights for dashboard
    getRecentFlights: (size = 10) =>
        apiClient.get<PageResponse<Flight>>('/flights', { params: { size, page: 0 } }),

    // Get flights by status for stats
    getFlightsByStatus: (status: string) =>
        apiClient.get<PageResponse<Flight>>(`/flights/status/${status}`),

    // Get today's flights
    getTodaysFlights: () => {
        const today = new Date().toISOString().split('T')[0]
        return apiClient.get<PageResponse<Flight>>(`/flights/date/${today}`)
    },
}