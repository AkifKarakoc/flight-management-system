// utils/error.ts
export function getErrorMessage(
    error: unknown,
    fallback = 'An unexpected error occurred'
): string {
    if (error && typeof error === 'object') {
        const err = error as any
        const data = err?.response?.data

        if (data) {
            if (typeof data.message === 'string' && data.message) {
                return data.message
            }
            if (typeof data.error === 'string' && data.error) {
                return data.error
            }
            if (Array.isArray(data.errors) && data.errors.length > 0) {
                return data.errors.join(', ')
            }
            if (Array.isArray(data.fieldErrors) && Object.keys(data.fieldErrors).length > 0) {
                return Object.values(data.fieldErrors).join(', ')
            }
        }

        if (typeof err?.message === 'string' && err.message) {
            return err.message
        }
    }

    return fallback
}
