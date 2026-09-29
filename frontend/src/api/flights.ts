// src/api/flights.ts
import { apiClient } from './client'
import type { Flight, FlightRequest, PageResponse } from '@/types/api'

export const flightApi = {
    // Get paginated flights with filters
    getFlights: (params?: {
        page?: number
        size?: number
        status?: string
        date?: string
        airlineId?: number
        originAirportId?: number
        destinationAirportId?: number
    }) => apiClient.get<PageResponse<Flight>>('/flights', { params }),

    // Get single flight by ID
    getFlight: (id: number) =>
        apiClient.get<Flight>(`/flights/${id}`),

    // Create new flight
    createFlight: (data: FlightRequest) =>
        apiClient.post<Flight>('/flights', data),

    // Update existing flight
    updateFlight: (id: number, data: FlightRequest) =>
        apiClient.put<Flight>(`/flights/${id}`, data),

    // Delete flight
    deleteFlight: (id: number) =>
        apiClient.delete(`/flights/${id}`),

    // Update flight status
    updateFlightStatus: (id: number, status: string) =>
        apiClient.patch(`/flights/${id}/status`, { status }),

    // Get flights by status
    getFlightsByStatus: (status: string, params?: { page?: number; size?: number }) =>
        apiClient.get<PageResponse<Flight>>(`/flights/status/${status}`, { params }),

    // Check if flight exists
    checkFlightExists: (flightNumber: string, date: string) =>
        apiClient.get<boolean>('/flights/exists', {
            params: { flightNumber, date }
        }),

    // Get flights by date
    getFlightsByDate: (date: string, params?: { page?: number; size?: number }) =>
        apiClient.get<PageResponse<Flight>>(`/flights/date/${date}`, { params }),

    // Get flights by date range
    getFlightsByDateRange: (startDate: string, endDate: string, params?: { page?: number; size?: number }) =>
        apiClient.get<PageResponse<Flight>>('/flights/date-range', {
            params: { startDate, endDate, ...params }
        }),
}