// router/index.ts
import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/LoginView.vue'),
        meta: { requiresGuest: true }
    },
    {
        path: '/',
        name: 'Dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/airports',
        name: 'Airports',
        component: () => import('@/views/reference/AirportsView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/airlines',
        name: 'Airlines',
        component: () => import('@/views/reference/AirlinesView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/aircraft',
        name: 'Aircraft',
        component: () => import('@/views/reference/AircraftView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/routes',
        name: 'Routes',
        component: () => import('@/views/routes/RoutesView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/flights',
        name: 'Flights',
        component: () => import('@/views/flights/FlightsView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/flights/create',
        name: 'CreateFlight',
        component: () => import('@/views/flights/CreateFlightView.vue'),
        meta: { requiresAuth: true }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach(async (to, from, next) => {
    const authStore = useAuthStore()

    if (to.meta.requiresAuth) {
        if (!authStore.isAuthenticated) {
            next('/login')
            return
        }

        // Validate token on protected routes
        const isValid = await authStore.validateToken()
        if (!isValid) {
            next('/login')
            return
        }
    }

    if (to.meta.requiresGuest && authStore.isAuthenticated) {
        next('/')
        return
    }

    next()
})

export default router