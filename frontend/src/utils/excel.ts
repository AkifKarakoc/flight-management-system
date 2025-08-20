// src/utils/excel.ts
export const downloadBlob = (blob: Blob, filename: string) => {
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = filename
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
}

export const formatFileName = (prefix: string, extension: string = 'xlsx'): string => {
    const now = new Date()
    const timestamp = now.toISOString().slice(0, 19).replace(/[:-]/g, '')
    return `${prefix}_${timestamp}.${extension}`
}

export const validateExcelFile = (file: File): { valid: boolean; error?: string } => {
    // Check file type
    const validTypes = [
        'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', // .xlsx
        'application/vnd.ms-excel' // .xls
    ]

    if (!validTypes.includes(file.type)) {
        return { valid: false, error: 'Please select a valid Excel file (.xlsx or .xls)' }
    }

    // Check file size (max 10MB)
    const maxSize = 10 * 1024 * 1024 // 10MB
    if (file.size > maxSize) {
        return { valid: false, error: 'File size must be less than 10MB' }
    }

    return { valid: true }
}

export const getFileInfo = (file: File) => {
    const sizeInMB = (file.size / (1024 * 1024)).toFixed(2)
    return {
        name: file.name,
        size: `${sizeInMB} MB`,
        type: file.type,
        lastModified: new Date(file.lastModified).toLocaleDateString()
    }
}