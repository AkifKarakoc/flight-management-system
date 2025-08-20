// src/stores/dashboard.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { dashboardApi } from '@/api/dashboard'
import type { Flight } from '@/types/api'

export const useDashboardStore = defineStore('dashboard', () => {
    const recentFlights = ref<Flight[]>([])
    const todaysFlights = ref<Flight[]>([])
    const loading = ref(false)

    const stats = computed(() => {
        const total = todaysFlights.value.length
        const scheduled = todaysFlights.value.filter(f => f.status === 'SCHEDULED').length
        const delayed = todaysFlights.value.filter(f => f.isDelayed).length
        const departed = todaysFlights.value.filter(f => f.status === 'DEPARTED').length
        const arrived = todaysFlights.value.filter(f => f.status === 'ARRIVED').length

        return { total, scheduled, delayed, departed, arrived }
    })

    const loadDashboardData = async () => {
        loading.value = true
        try {
            const [recentResponse, todaysResponse] = await Promise.all([
                dashboardApi.getRecentFlights(10),
                dashboardApi.getTodaysFlights()
            ])

            recentFlights.value = recentResponse.data.content
            todaysFlights.value = todaysResponse.data.content
        } catch (error) {
            console.error('Failed to load dashboard data:', error)
        } finally {
            loading.value = false
        }
    }

    return {
        recentFlights,
        todaysFlights,
        loading,
        stats,
        loadDashboardData
    }
})