// directives/permission.ts
import type { Directive, DirectiveBinding } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { hasAnyRole, type Role } from '@/utils/permissions'

export const permission: Directive<HTMLElement, Role | Role[]> = {
    mounted(el: HTMLElement, binding: DirectiveBinding<Role | Role[]>) {
        const authStore = useAuthStore()
        const userRole = authStore.user?.role
        if (!hasAnyRole(userRole, binding.value)) {
            el.parentNode?.removeChild(el)
        }
    }
}
