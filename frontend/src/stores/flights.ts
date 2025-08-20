// src/stores/flights.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { flightApi } from '@/api/flights'
import type {Flight, FlightRequest} from '@/types/api'

export const useFlightStore = defineStore('flights', () => {
    const flights = ref<Flight[]>([])
    const currentFlight = ref<Flight | null>(null)
    const pagination = ref({
        totalElements: 0,
        totalPages: 0,
        currentPage: 0,
        size: 20
    })
    const loading = ref(false)

    // Filters
    const filters = ref({
        status: '',
        date: '',
        airlineId: undefined as number | undefined,
        originAirportId: undefined as number | undefined,
        destinationAirportId: undefined as number | undefined,
        dateRange: [] as string[]
    })

    // Computed properties
    const recentFlights = computed(() =>
        flights.value.slice(0, 10)
    )

    const delayedFlights = computed(() =>
        flights.value.filter(f => f.isDelayed)
    )

    const activeFlights = computed(() =>
        flights.value.filter(f =>
            f.status === 'SCHEDULED' ||
            f.status === 'DEPARTED' ||
            f.status === 'EN_ROUTE'
        )
    )

    const completedFlights = computed(() =>
        flights.value.filter(f => f.status === 'ARRIVED')
    )

    // Main load function with filters
    const loadFlights = async (page = 0, size = 20, customFilters = {}) => {
        loading.value = true
        try {
            const params: Record<string, any> = {
                page,
                size,
                ...filters.value,
                ...customFilters
            }

            // Clean up undefined values
            Object.keys(params).forEach(key => {
                if (params[key] === undefined || params[key] === '') {
                    delete params[key]
                }
            })

            console.log('API call params:', params)
            const { data } = await flightApi.getFlights(params)
            console.log('API response:', data)
            console.log('Content array:', data.content)

            flights.value = data.content
            pagination.value = {
                totalElements: data.totalElements,
                totalPages: data.totalPages,
                currentPage: data.number,
                size: data.size
            }
            return data
        } catch (error) {
            console.error('Failed to load flights:', error)
            throw error
        } finally {
            loading.value = false
        }
    }

    const refreshFlights = async () => {
        flights.value = []
        return loadFlights()
    }

    const loadFlight = async (id: number) => {
        loading.value = true
        try {
            const { data } = await flightApi.getFlight(id)
            currentFlight.value = data
            return data
        } catch (error) {
            console.error('Failed to load flight:', error)
            throw error
        } finally {
            loading.value = false
        }
    }

    const createFlight = async (flightData: FlightRequest): Promise<Flight> => {
        loading.value = true
        try {
            const { data } = await flightApi.createFlight(flightData)
            flights.value.unshift(data)
            return data
        } catch (error) {
            console.error('Failed to create flight:', error)
            throw error
        } finally {
            loading.value = false
        }
    }

    const updateFlight = async (id: number, flightData: FlightRequest): Promise<Flight> => {
        loading.value = true
        try {
            const { data } = await flightApi.updateFlight(id, flightData)
            const index = flights.value.findIndex(f => f.id === id)
            if (index !== -1) {
                flights.value[index] = data
            }
            return data
        } catch (error) {
            console.error('Failed to update flight:', error)
            throw error
        } finally {
            loading.value = false
        }
    }

    const updateFlightStatus = async (id: number, status: string) => {
        try {
            await flightApi.updateFlightStatus(id, status)
            const index = flights.value.findIndex(f => f.id === id)
            if (index !== -1) {
                flights.value[index].status = status as any
            }
        } catch (error) {
            console.error('Failed to update flight status:', error)
            throw error
        }
    }

    const deleteFlight = async (id: number) => {
        loading.value = true
        try {
            await flightApi.deleteFlight(id)
            flights.value = flights.value.filter(f => f.id !== id)
        } catch (error) {
            console.error('Failed to delete flight:', error)
            throw error
        } finally {
            loading.value = false
        }
    }

    // Filter management
    const setFilter = (key: string, value: any) => {
        (filters.value as Record<string, any>)[key] = value
    }

    const clearFilters = () => {
        filters.value = {
            status: '',
            date: '',
            airlineId: undefined,
            originAirportId: undefined,
            destinationAirportId: undefined,
            dateRange: []
        }
    }

    const applyFilters = async () => {
        await loadFlights(0, pagination.value.size)
    }

    // Search flights by flight number
    const searchFlights = (query: string) => {
        if (!query) return flights.value

        return flights.value.filter(flight =>
            flight.flightNumber.toLowerCase().includes(query.toLowerCase()) ||
            flight.airline.name.toLowerCase().includes(query.toLowerCase()) ||
            flight.route.originAirport.iata.toLowerCase().includes(query.toLowerCase()) ||
            flight.route.destinationAirport.iata.toLowerCase().includes(query.toLowerCase())
        )
    }

    const checkFlightExists = async (flightNumber: string, date: string) => {
        try {
            const { data } = await flightApi.checkFlightExists(flightNumber, date)
            return data
        } catch (error) {
            console.error('Failed to check flight existence:', error)
            return false
        }
    }

    return {
        flights,
        currentFlight,
        pagination,
        loading,
        filters,
        recentFlights,
        delayedFlights,
        activeFlights,
        completedFlights,
        loadFlights,
        refreshFlights,
        loadFlight,
        createFlight,
        updateFlight,
        updateFlightStatus,
        deleteFlight,
        setFilter,
        clearFilters,
        applyFilters,
        searchFlights,
        checkFlightExists
    }
})