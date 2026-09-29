// utils/permissions.ts
export type Role = 'SUPER_ADMIN' | 'ADMIN' | 'OPERATOR' | 'VIEWER'

export const ROLES = {
    SUPER_ADMIN: 'SUPER_ADMIN',
    ADMIN: 'ADMIN',
    OPERATOR: 'OPERATOR',
    VIEWER: 'VIEWER'
} as const

// Mirrors the backend role hierarchy: SUPER_ADMIN inherits every ADMIN permission
const INHERITED_ROLES: Partial<Record<Role, readonly Role[]>> = {
    SUPER_ADMIN: [ROLES.ADMIN]
}

function effectiveRoles(userRole: string): Role[] {
    return [userRole as Role, ...(INHERITED_ROLES[userRole as Role] ?? [])]
}

export function hasAnyRole(
    userRole: string | null | undefined,
    roles: Role | readonly Role[]
): boolean {
    if (!userRole) return false
    const allowed = Array.isArray(roles) ? roles : [roles]
    return effectiveRoles(userRole).some(r => allowed.includes(r))
}

export function hasRole(
    userRole: string | null | undefined,
    role: Role
): boolean {
    return hasAnyRole(userRole, role)
}
