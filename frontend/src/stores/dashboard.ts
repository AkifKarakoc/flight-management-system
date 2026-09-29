// src/stores/dashboard.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { dashboardApi } from '@/api/dashboard'
import type { Flight } from '@/types/api'

type ServiceStatus = 'online' | 'offline' | 'checking'

interface SystemStatus {
    flightService: ServiceStatus
    referenceService: ServiceStatus
    database: ServiceStatus
}

export const useDashboardStore = defineStore('dashboard', () => {
    const recentFlights = ref<Flight[]>([])
    const todaysFlights = ref<Flight[]>([])
    const network = ref({ airlines: 0, airports: 0, aircraft: 0, routes: 0 })
    const systemStatus = ref<SystemStatus>({
        flightService: 'checking',
        referenceService: 'checking',
        database: 'checking'
    })
    const lastUpdated = ref<string>('')
    const loading = ref(false)

    const stats = computed(() => {
        const total = todaysFlights.value.length
        const scheduled = todaysFlights.value.filter(f => f.status === 'SCHEDULED').length
        const delayed = todaysFlights.value.filter(f => f.isDelayed === true).length
        const inFlight = todaysFlights.value.filter(
            f => f.status === 'DEPARTED' || f.status === 'EN_ROUTE'
        ).length
        const arrived = todaysFlights.value.filter(f => f.status === 'ARRIVED').length

        return { total, scheduled, delayed, inFlight, arrived }
    })

    const loadDashboardData = async () => {
        loading.value = true

        const results = await Promise.allSettled([
            dashboardApi.getRecentFlights(10),
            dashboardApi.getTodaysFlights(),
            dashboardApi.getAllAirlines(),
            dashboardApi.getAllAirports(),
            dashboardApi.getAllAircraft(),
            dashboardApi.getRoutesTotal()
        ])

        const [recentRes, todaysRes, airlinesRes, airportsRes, aircraftRes, routesRes] = results

        let flightServiceOnline = false
        if (recentRes.status === 'fulfilled') {
            recentFlights.value = recentRes.value.data.content
            flightServiceOnline = true
        }
        if (todaysRes.status === 'fulfilled') {
            todaysFlights.value = todaysRes.value.data.content
            flightServiceOnline = true
        }
        systemStatus.value.flightService = flightServiceOnline ? 'online' : 'offline'

        let referenceServiceOnline = false
        if (airlinesRes.status === 'fulfilled') {
            network.value.airlines = airlinesRes.value.data.length
            referenceServiceOnline = true
        }
        if (airportsRes.status === 'fulfilled') {
            network.value.airports = airportsRes.value.data.length
            referenceServiceOnline = true
        }
        if (aircraftRes.status === 'fulfilled') {
            network.value.aircraft = aircraftRes.value.data.length
            referenceServiceOnline = true
        }
        systemStatus.value.referenceService = referenceServiceOnline ? 'online' : 'offline'

        if (routesRes.status === 'fulfilled') {
            network.value.routes = routesRes.value.data.totalElements
        }

        systemStatus.value.database =
            systemStatus.value.flightService === 'online' &&
            systemStatus.value.referenceService === 'online'
                ? 'online'
                : 'offline'

        lastUpdated.value = new Date().toLocaleTimeString('tr-TR', {
            hour: '2-digit',
            minute: '2-digit'
        })

        loading.value = false
    }

    return {
        recentFlights,
        todaysFlights,
        network,
        systemStatus,
        lastUpdated,
        loading,
        stats,
        loadDashboardData
    }
})
