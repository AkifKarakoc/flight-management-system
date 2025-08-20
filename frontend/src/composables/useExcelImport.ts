// src/composables/useExcelImport.ts
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { excelApi, type ImportResponse } from '@/api/excel'
import { downloadBlob, formatFileName, validateExcelFile } from '@/utils/excel'

export function useExcelImport() {
    const importing = ref(false)
    const exporting = ref(false)
    const downloadingTemplate = ref(false)

    const importResults = ref<ImportResponse | null>(null)

    const downloadTemplate = async () => {
        downloadingTemplate.value = true
        try {
            const { data } = await excelApi.downloadFlightTemplate()
            const filename = formatFileName('flight_template')
            downloadBlob(data, filename)
            ElMessage.success('Template downloaded successfully')
        } catch (error) {
            console.error('Failed to download template:', error)
            ElMessage.error('Failed to download template')
        } finally {
            downloadingTemplate.value = false
        }
    }

    const exportFlights = async (filters = {}) => {
        exporting.value = true
        try {
            const { data } = await excelApi.exportFlights(filters)
            const filename = formatFileName('flights_export')
            downloadBlob(data, filename)
            ElMessage.success('Flights exported successfully')
        } catch (error) {
            console.error('Failed to export flights:', error)
            ElMessage.error('Failed to export flights')
        } finally {
            exporting.value = false
        }
    }

    const importFlights = async (file: File): Promise<ImportResponse | null> => {
        // Validate file
        const validation = validateExcelFile(file)
        if (!validation.valid) {
            ElMessage.error(validation.error!)
            return null
        }

        importing.value = true
        try {
            const { data } = await excelApi.importFlights(file)
            importResults.value = data

            if (data.success) {
                ElMessage.success(`Successfully imported ${data.successCount} flights`)
            } else {
                ElMessage.warning(`Import completed with ${data.failureCount} errors`)
            }

            return data
        } catch (error: any) {
            console.error('Failed to import flights:', error)
            const errorMessage = error.response?.data?.message || 'Failed to import flights'
            ElMessage.error(errorMessage)
            return null
        } finally {
            importing.value = false
        }
    }

    const resetResults = () => {
        importResults.value = null
    }

    return {
        importing,
        exporting,
        downloadingTemplate,
        importResults,
        downloadTemplate,
        exportFlights,
        importFlights,
        resetResults
    }
}