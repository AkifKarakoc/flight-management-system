// src/composables/useFlightFilters.ts
import { ref, computed } from 'vue'
import { useFlightStore } from '@/stores/flights'
import { useReferenceStore } from '@/stores/reference'

export function useFlightFilters() {
    const flightStore = useFlightStore()
    const referenceStore = useReferenceStore()

    const showFilters = ref(false)

    // Filter options
    const statusOptions = [
        { label: 'All Status', value: '' },
        { label: 'Scheduled', value: 'SCHEDULED' },
        { label: 'Delayed', value: 'DELAYED' },
        { label: 'Departed', value: 'DEPARTED' },
        { label: 'En Route', value: 'EN_ROUTE' },
        { label: 'Arrived', value: 'ARRIVED' },
        { label: 'Cancelled', value: 'CANCELLED' }
    ]

    const airlineOptions = computed(() => [
        { label: 'All Airlines', value: undefined },
        ...referenceStore.airlines.map(airline => ({
            label: `${airline.iata} - ${airline.name}`,
            value: airline.id
        }))
    ])

    const airportOptions = computed(() => [
        { label: 'All Airports', value: undefined },
        ...referenceStore.airports.map(airport => ({
            label: `${airport.iata} - ${airport.name} (${airport.city})`,
            value: airport.id
        }))
    ])

    // Quick filter actions
    const filterByStatus = (status: string) => {
        flightStore.setFilter('status', status)
        flightStore.applyFilters()
    }

    const filterByToday = () => {
        const today = new Date().toISOString().split('T')[0]
        flightStore.setFilter('date', today)
        flightStore.applyFilters()
    }

    const filterByDelayed = () => {
        filterByStatus('DELAYED')
    }

    const filterByAirline = (airlineId: number) => {
        flightStore.setFilter('airlineId', airlineId)
        flightStore.applyFilters()
    }

    const clearAllFilters = () => {
        flightStore.clearFilters()
        flightStore.applyFilters()
    }

    // Date range helper
    const getDateRangeShortcuts = () => [
        {
            text: 'Today',
            value: () => {
                const today = new Date()
                return [today, today]
            }
        },
        {
            text: 'Tomorrow',
            value: () => {
                const tomorrow = new Date()
                tomorrow.setDate(tomorrow.getDate() + 1)
                return [tomorrow, tomorrow]
            }
        },
        {
            text: 'This Week',
            value: () => {
                const start = new Date()
                const end = new Date()
                start.setDate(start.getDate() - start.getDay())
                end.setDate(start.getDate() + 6)
                return [start, end]
            }
        },
        {
            text: 'Next Week',
            value: () => {
                const start = new Date()
                const end = new Date()
                start.setDate(start.getDate() + (7 - start.getDay()))
                end.setDate(start.getDate() + 6)
                return [start, end]
            }
        }
    ]

    const formatDateForApi = (date: Date) => {
        return date.toISOString().split('T')[0]
    }

    return {
        showFilters,
        statusOptions,
        airlineOptions,
        airportOptions,
        filterByStatus,
        filterByToday,
        filterByDelayed,
        filterByAirline,
        clearAllFilters,
        getDateRangeShortcuts,
        formatDateForApi
    }
}