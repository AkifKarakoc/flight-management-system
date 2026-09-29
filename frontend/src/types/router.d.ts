// types/router.d.ts
import 'vue-router'

declare module 'vue-router' {
    interface RouteMeta {
        requiresAuth?: boolean
        requiresGuest?: boolean
        roles?: string[]
        superAdminOnly?: boolean
    }
}
