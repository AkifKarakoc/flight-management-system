// src/stores/reference.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { referenceApi } from '@/api/reference'
import type { Airport, Airline, Aircraft } from '@/types/api'

export const useReferenceStore = defineStore('reference', () => {
    const airports = ref<Airport[]>([])
    const airlines = ref<Airline[]>([])
    const aircraft = ref<Aircraft[]>([])
    const loading = ref(false)

    // Airports
    const loadAirports = async () => {
        if (airports.value.length > 0) return airports.value

        loading.value = true
        try {
            const { data } = await referenceApi.getAllAirports()
            airports.value = data.filter(a => a.active)
            return airports.value
        } catch (error) {
            console.error('Failed to load airports:', error)
            return []
        } finally {
            loading.value = false
        }
    }

    const refreshAirports = async () => {
        airports.value = []
        return loadAirports()
    }

    // Airlines
    const loadAirlines = async () => {
        if (airlines.value.length > 0) return airlines.value

        loading.value = true
        try {
            const { data } = await referenceApi.getAirlineDropdown()
            airlines.value = data.filter(a => a.active)
            return airlines.value
        } catch (error) {
            console.error('Failed to load airlines:', error)
            return []
        } finally {
            loading.value = false
        }
    }

    const refreshAirlines = async () => {
        airlines.value = []
        return loadAirlines()
    }

    // Aircraft
    const loadAircraftByAirline = async (airlineId: number) => {
        loading.value = true
        try {
            const { data } = await referenceApi.getAircraftByAirline(airlineId)
            return data.filter(a => a.active)
        } catch (error) {
            console.error('Failed to load aircraft:', error)
            return []
        } finally {
            loading.value = false
        }
    }

    const loadAllAircraft = async () => {
        loading.value = true
        try {
            const { data } = await referenceApi.getAllAircraft()
            aircraft.value = data.filter(a => a.active)
            return aircraft.value
        } catch (error) {
            console.error('Failed to load aircraft:', error)
            return []
        } finally {
            loading.value = false
        }
    }

    // Search functions
    const searchAirports = async (query: string) => {
        if (!query) return airports.value

        try {
            const { data } = await referenceApi.searchAirports(query)
            return data.filter(a => a.active)
        } catch (error) {
            console.error('Failed to search airports:', error)
            return []
        }
    }

    const searchAirlines = async (query: string) => {
        if (!query) return airlines.value

        try {
            const { data } = await referenceApi.searchAirlines(query)
            return data.filter(a => a.active)
        } catch (error) {
            console.error('Failed to search airlines:', error)
            return []
        }
    }

    // Return object'e ekleyin:
    return {
        airports,
        airlines,
        aircraft,
        loading,
        loadAirports,
        refreshAirports,
        loadAirlines,
        refreshAirlines,
        loadAircraftByAirline,
        loadAllAircraft,
        searchAirports,  // Bu satırı ekleyin
        searchAirlines
    }
})