package com.referenceservice.entity.enums;

/**
 * Enumeration defining user roles and their access levels in the system.
 * Each role has different permissions for CRUD operations and system management.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
public enum UserRole {

    /**
     * System owner role, created once at startup and never assignable through the API
     * - Everything ADMIN can do (via role hierarchy)
     * - The only role allowed to manage users
     * - Cannot be modified, deactivated or deleted
     */
    SUPER_ADMIN,

    /**
     * Administrator role with full system access
     * - Full CRUD operations on all entities
     * - System configuration access
     * - Access to all reports and analytics
     * - Cannot manage users
     */
    ADMIN,

    /**
     * Operator role with flight management access
     * - Full CRUD operations on flights
     * - Read access to reference data
     * - Limited reporting access
     * - Cannot manage users or system settings
     */
    OPERATOR,

    /**
     * Viewer role with read-only access
     * - Read-only access to all data
     * - Can view reports and analytics
     * - Cannot create, update, or delete any data
     * - Cannot access administrative functions
     */
    VIEWER
}