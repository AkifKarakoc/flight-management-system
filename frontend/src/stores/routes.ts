// src/stores/routes.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { routeApi } from '@/api/routes'
import type { Route, RouteRequest, PageResponse } from '@/types/api'

export const useRouteStore = defineStore('routes', () => {
    const routes = ref<Route[]>([])
    const currentRoute = ref<Route | null>(null)
    const pagination = ref({
        totalElements: 0,
        totalPages: 0,
        currentPage: 0,
        size: 20
    })
    const loading = ref(false)

    const loadRoutes = async (page = 0, size = 20) => {
        loading.value = true
        try {
            const { data } = await routeApi.getRoutes({ page, size })
            routes.value = data.content
            pagination.value = {
                totalElements: data.totalElements,
                totalPages: data.totalPages,
                currentPage: data.number,
                size: data.size
            }
            return data
        } catch (error) {
            console.error('Failed to load routes:', error)
            throw error
        } finally {
            loading.value = false
        }
    }

    const refreshRoutes = async () => {
        routes.value = []
        return loadRoutes()
    }

    const loadRoute = async (id: number) => {
        loading.value = true
        try {
            const { data } = await routeApi.getRoute(id)
            currentRoute.value = data
            return data
        } catch (error) {
            console.error('Failed to load route:', error)
            throw error
        } finally {
            loading.value = false
        }
    }

    const createRoute = async (routeData: RouteRequest) => {
        loading.value = true
        try {
            const { data } = await routeApi.createRoute(routeData)
            routes.value.unshift(data)
            return data
        } catch (error) {
            console.error('Failed to create route:', error)
            throw error
        } finally {
            loading.value = false
        }
    }

    const updateRoute = async (id: number, routeData: RouteRequest) => {
        loading.value = true
        try {
            const { data } = await routeApi.updateRoute(id, routeData)
            const index = routes.value.findIndex(r => r.id === id)
            if (index !== -1) {
                routes.value[index] = data
            }
            return data
        } catch (error) {
            console.error('Failed to update route:', error)
            throw error
        } finally {
            loading.value = false
        }
    }

    const deleteRoute = async (id: number) => {
        loading.value = true
        try {
            await routeApi.deleteRoute(id)
            routes.value = routes.value.filter(r => r.id !== id)
        } catch (error) {
            console.error('Failed to delete route:', error)
            throw error
        } finally {
            loading.value = false
        }
    }

    const searchRoutes = async (query: string) => {
        if (!query) return routes.value

        try {
            const { data } = await routeApi.searchRoutes(query)
            return data
        } catch (error) {
            console.error('Failed to search routes:', error)
            return []
        }
    }

    const getPopularRoutes = async () => {
        try {
            const { data } = await routeApi.getPopularRoutes()
            return data
        } catch (error) {
            console.error('Failed to load popular routes:', error)
            return []
        }
    }

    const checkRouteExists = async (originId: number, destinationId: number, viaAirports?: number[]) => {
        try {
            const { data } = await routeApi.checkRouteExists(originId, destinationId, viaAirports)
            return data
        } catch (error) {
            console.error('Failed to check route existence:', error)
            return false
        }
    }

    return {
        routes,
        currentRoute,
        pagination,
        loading,
        loadRoutes,
        refreshRoutes,
        loadRoute,
        createRoute,
        updateRoute,
        deleteRoute,
        searchRoutes,
        getPopularRoutes,
        checkRouteExists
    }
})