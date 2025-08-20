// src/api/excel.ts
import { apiClient } from './client'
import type { Flight } from '@/types/api'

export interface ImportResponse {
    success: boolean
    message: string
    totalCount: number
    successCount: number
    failureCount: number
    errors: string[]
}

export const excelApi = {
    // Download Excel template for flights
    downloadFlightTemplate: () =>
        apiClient.get('/excel/template/flights', {
            responseType: 'blob',
            headers: {
                'Accept': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
            }
        }),

    // Export flights to Excel
    exportFlights: (params?: {
        status?: string
        date?: string
        airlineId?: number
        startDate?: string
        endDate?: string
    }) =>
        apiClient.get('/excel/export/flights', {
            params,
            responseType: 'blob',
            headers: {
                'Accept': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
            }
        }),

    // Import flights from Excel
    importFlights: (file: File) => {
        const formData = new FormData()
        formData.append('file', file)

        return apiClient.post<ImportResponse>('/excel/import/flights', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })
    }
}