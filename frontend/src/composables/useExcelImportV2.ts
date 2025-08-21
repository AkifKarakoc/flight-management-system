import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { excelApi } from '@/api/excel'
import type { ImportPreviewResponse, PreviewRow } from '@/types/excel'

/**
 * Enhanced Excel Import Composable with Preview & Validation
 * Supports user-friendly IATA code-based imports
 */
export function useExcelImportV2() {
  const importing = ref(false)
  const previewing = ref(false) 
  const downloadingTemplate = ref(false)
  const previewData = ref<ImportPreviewResponse | null>(null)
  
  // Import statistics
  const importStats = reactive({
    total: 0,
    valid: 0,
    invalid: 0,
    imported: 0,
    errors: [] as string[]
  })

  /**
   * Downloads user-friendly Excel template
   */
  const downloadTemplate = async (): Promise<void> => {
    downloadingTemplate.value = true
    try {
      const blob = await excelApi.downloadTemplate()
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `flight_import_template_${Date.now()}.xlsx`
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
      
      ElMessage.success('Template downloaded successfully')
    } catch (error) {
      console.error('Template download failed:', error)
      ElMessage.error('Failed to download template')
    } finally {
      downloadingTemplate.value = false
    }
  }

  /**
   * Previews Excel file with validation
   */
  const previewFile = async (file: File): Promise<ImportPreviewResponse | null> => {
    if (!validateFile(file)) return null
    
    previewing.value = true
    try {
      const formData = new FormData()
      formData.append('file', file)
      
      const response = await excelApi.previewImport(formData)
      previewData.value = response
      
      // Update stats
      importStats.total = response.totalRows
      importStats.valid = response.validRows  
      importStats.invalid = response.invalidRows
      importStats.errors = response.globalErrors || []
      
      ElMessage.success(`Preview completed: ${response.validRows} valid, ${response.invalidRows} invalid rows`)
      return response
      
    } catch (error: any) {
      console.error('Preview failed:', error)
      ElMessage.error(error?.message || 'Preview failed')
      return null
    } finally {
      previewing.value = false
    }
  }

  /**
   * Imports all valid flights (full import)
   */
  const importAllValid = async (file: File): Promise<boolean> => {
    if (!validateFile(file)) return false
    
    importing.value = true
    try {
      const formData = new FormData()
      formData.append('file', file)
      
      const response = await excelApi.importFlights(formData)
      
      // Update stats
      importStats.imported = response.successCount
      importStats.errors = response.errors || []
      
      if (response.success && response.successCount > 0) {
        ElMessage.success(`Successfully imported ${response.successCount} flights`)
        return true
      } else if (response.failureCount > 0) {
        ElMessage.warning(`Import completed with ${response.failureCount} errors`)
        return response.successCount > 0
      } else {
        ElMessage.error('No flights were imported')
        return false
      }
      
    } catch (error: any) {
      console.error('Import failed:', error)
      ElMessage.error(error?.message || 'Import failed')
      return false
    } finally {
      importing.value = false
    }
  }

  /**
   * Imports only valid flights (partial import)
   */
  const importValidOnly = async (file: File): Promise<boolean> => {
    if (!validateFile(file)) return false
    
    importing.value = true
    try {
      const formData = new FormData()
      formData.append('file', file)
      
      const response = await excelApi.importFlightsPartial(formData)
      
      // Update stats
      importStats.imported = response.successCount
      importStats.errors = response.errors || []
      
      if (response.success && response.successCount > 0) {
        ElMessage.success(`Successfully imported ${response.successCount} flights (${importStats.invalid} rows skipped)`)
        return true
      } else {
        ElMessage.error('No valid flights found to import')
        return false
      }
      
    } catch (error: any) {
      console.error('Partial import failed:', error)
      ElMessage.error(error?.message || 'Partial import failed')
      return false
    } finally {
      importing.value = false
    }
  }

  /**
   * Shows import confirmation dialog with preview statistics
   */
  const showImportConfirmation = async (previewResponse: ImportPreviewResponse): Promise<'all' | 'valid' | 'cancel'> => {
    const { validRows, invalidRows, totalRows } = previewResponse
    
    if (validRows === 0) {
      ElMessage.error('No valid flights found to import')
      return 'cancel'
    }
    
    if (invalidRows === 0) {
      // All rows valid - direct import
      const confirmed = await ElMessageBox.confirm(
        `All ${totalRows} flights are valid. Proceed with import?`,
        'Confirm Import',
        {
          confirmButtonText: 'Import All',
          cancelButtonText: 'Cancel',
          type: 'success'
        }
      ).catch(() => false)
      
      return confirmed ? 'all' : 'cancel'
    }
    
    // Mixed results - show options
    return await ElMessageBox({
      title: 'Import Options',
      message: `
        <div style="margin: 16px 0;">
          <p><strong>Import Summary:</strong></p>
          <ul style="margin: 8px 0; padding-left: 20px;">
            <li>Total rows: ${totalRows}</li>
            <li style="color: #67C23A;">Valid flights: ${validRows}</li>
            <li style="color: #F56C6C;">Invalid flights: ${invalidRows}</li>
          </ul>
          <p>How would you like to proceed?</p>
        </div>
      `,
      dangerouslyUseHTMLString: true,
      showCancelButton: true,
      showClose: false,
      confirmButtonText: 'Import All Valid',
      cancelButtonText: 'Cancel',
      distinguishCancelAndClose: true,
      beforeClose: (action, instance, done) => {
        if (action === 'confirm') {
          done('valid')
        } else {
          done('cancel')
        }
      }
    }).catch(() => 'cancel') as Promise<'all' | 'valid' | 'cancel'>
  }

  /**
   * Complete import workflow with preview
   */
  const importWithPreview = async (file: File): Promise<boolean> => {
    // Step 1: Preview
    const previewResponse = await previewFile(file)
    if (!previewResponse || !previewResponse.canProceed) {
      return false
    }
    
    // Step 2: Show confirmation
    const choice = await showImportConfirmation(previewResponse)
    if (choice === 'cancel') {
      return false
    }
    
    // Step 3: Import based on choice
    if (choice === 'valid') {
      return await importValidOnly(file)
    } else {
      return await importAllValid(file)
    }
  }

  /**
   * Exports current flights to Excel
   */
  const exportFlights = async (filters?: any): Promise<void> => {
    try {
      const blob = await excelApi.exportFlights(filters)
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `flights_export_${new Date().toISOString().split('T')[0]}.xlsx`
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
      
      ElMessage.success('Flights exported successfully')
    } catch (error) {
      console.error('Export failed:', error)
      ElMessage.error('Failed to export flights')
    }
  }

  /**
   * Validates uploaded file
   */
  const validateFile = (file: File): boolean => {
    // File size check (10MB limit)
    const maxSize = 10 * 1024 * 1024
    if (file.size > maxSize) {
      ElMessage.error('File size exceeds 10MB limit')
      return false
    }
    
    // File type check
    const validTypes = [
      'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
      'application/vnd.ms-excel'
    ]
    
    if (!validTypes.includes(file.type)) {
      ElMessage.error('Please upload a valid Excel file (.xlsx)')
      return false
    }
    
    return true
  }

  /**
   * Gets validation errors for a specific row
   */
  const getRowErrors = (rowNumber: number): string[] => {
    if (!previewData.value) return []
    
    const row = previewData.value.rows.find(r => r.rowNumber === rowNumber)
    return row?.errors?.map(e => e.message) || []
  }

  /**
   * Gets validation warnings for a specific row
   */
  const getRowWarnings = (rowNumber: number): string[] => {
    if (!previewData.value) return []
    
    const row = previewData.value.rows.find(r => r.rowNumber === rowNumber)
    return row?.warnings || []
  }

  /**
   * Resets all state
   */
  const resetState = (): void => {
    previewData.value = null
    importStats.total = 0
    importStats.valid = 0
    importStats.invalid = 0
    importStats.imported = 0
    importStats.errors = []
  }

  return {
    // State
    importing,
    previewing,
    downloadingTemplate,
    previewData,
    importStats,
    
    // Actions
    downloadTemplate,
    previewFile,
    importAllValid,
    importValidOnly,
    importWithPreview,
    exportFlights,
    
    // Utilities
    getRowErrors,
    getRowWarnings,
    resetState
  }
}