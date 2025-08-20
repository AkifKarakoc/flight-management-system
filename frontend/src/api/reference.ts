// src/api/reference.ts
import { apiClient } from './client'
import type { Airport, Airline, Aircraft, PageResponse } from '@/types/api'

export const referenceApi = {
    // Airports
    getAirports: (params?: { page?: number; size?: number }) =>
        apiClient.get<PageResponse<Airport>>('/airports', { params }),

    getAirport: (id: number) =>
        apiClient.get<Airport>(`/airports/${id}`),

    createAirport: (data: Partial<Airport>) =>
        apiClient.post<Airport>('/airports', data),

    updateAirport: (id: number, data: Partial<Airport>) =>
        apiClient.put<Airport>(`/airports/${id}`, data),

    deleteAirport: (id: number) =>
        apiClient.delete(`/airports/${id}`),

    deactivateAirport: (id: number) =>
        apiClient.put(`/airports/${id}/deactivate`),

    searchAirports: (query: string) =>
        apiClient.get<Airport[]>('/airports/search', { params: { query } }),

    getAirportByIata: (iata: string) =>
        apiClient.get<Airport>(`/airports/iata/${iata}`),

    getAllAirports: () =>
        apiClient.get<Airport[]>('/airports/all'),

    // Airlines
    getAirlines: (params?: { page?: number; size?: number }) =>
        apiClient.get<PageResponse<Airline>>('/airlines', { params }),

    getAirline: (id: number) =>
        apiClient.get<Airline>(`/airlines/${id}`),

    createAirline: (data: Partial<Airline>) =>
        apiClient.post<Airline>('/airlines', data),

    updateAirline: (id: number, data: Partial<Airline>) =>
        apiClient.put<Airline>(`/airlines/${id}`, data),

    deleteAirline: (id: number) =>
        apiClient.delete(`/airlines/${id}`),

    deactivateAirline: (id: number) =>
        apiClient.put(`/airlines/${id}/deactivate`),

    searchAirlines: (query: string) =>
        apiClient.get<Airline[]>('/airlines/search', { params: { query } }),

    getAirlineByIata: (iata: string) =>
        apiClient.get<Airline>(`/airlines/iata/${iata}`),

    getAirlineDropdown: () =>
        apiClient.get<Airline[]>('/airlines/dropdown'),

    getAllAirlines: () =>
        apiClient.get<Airline[]>('/airlines/all'),

    // Aircraft
    getAircraft: (params?: { page?: number; size?: number }) =>
        apiClient.get<PageResponse<Aircraft>>('/aircraft', { params }),

    getAircraftById: (id: number) =>
        apiClient.get<Aircraft>(`/aircraft/${id}`),

    createAircraft: (data: Partial<Aircraft>) =>
        apiClient.post<Aircraft>('/aircraft', data),

    updateAircraft: (id: number, data: Partial<Aircraft>) =>
        apiClient.put<Aircraft>(`/aircraft/${id}`, data),

    deleteAircraft: (id: number) =>
        apiClient.delete(`/aircraft/${id}`),

    deactivateAircraft: (id: number) =>
        apiClient.put(`/aircraft/${id}/deactivate`),

    getAircraftByRegistration: (registration: string) =>
        apiClient.get<Aircraft>(`/aircraft/registration/${registration}`),

    getAircraftByModel: (model: string) =>
        apiClient.get<Aircraft[]>(`/aircraft/model/${model}`),

    getAircraftDropdown: () =>
        apiClient.get<Aircraft[]>('/aircraft/dropdown'),

    getAircraftByAirline: (airlineId: number) =>
        apiClient.get<Aircraft[]>(`/aircraft/airline/${airlineId}`),

    getAllAircraft: () =>
        apiClient.get<Aircraft[]>('/aircraft/all'),
}