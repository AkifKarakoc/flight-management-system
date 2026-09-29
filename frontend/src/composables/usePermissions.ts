// composables/usePermissions.ts
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { hasAnyRole, hasRole, ROLES, type Role } from '@/utils/permissions'

export function usePermissions() {
    const authStore = useAuthStore()

    const role = computed<string | null>(() => authStore.user?.role ?? null)

    const isAdmin = computed(() => hasRole(role.value, ROLES.ADMIN))
    const isOperator = computed(() => hasRole(role.value, ROLES.OPERATOR))
    const isViewer = computed(() => hasRole(role.value, ROLES.VIEWER))

    // SUPER_ADMIN is a dedicated role; only it may manage users
    const isSuperAdmin = computed(() => role.value === ROLES.SUPER_ADMIN)

    // Reference data (airports, airlines, aircraft) can only be written by ADMIN
    const canWriteReference = computed(() => isAdmin.value)

    // Operations (flights, routes, excel import) can be written by ADMIN and OPERATOR
    const canWriteOperations = computed(() =>
        hasAnyRole(role.value, [ROLES.ADMIN, ROLES.OPERATOR])
    )

    const hasRoleCheck = (roles: Role | Role[]) => hasAnyRole(role.value, roles)

    return {
        role,
        isAdmin,
        isOperator,
        isViewer,
        isSuperAdmin,
        canWriteReference,
        canWriteOperations,
        hasRole: hasRoleCheck
    }
}
