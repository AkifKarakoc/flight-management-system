/**
 * Excel Import Types
 * TypeScript definitions for Excel import operations
 */

export interface FlightExcelImportRequest {
  rowNumber?: number
  flightNumber: string
  airlineIata: string
  aircraftRegistration: string
  originAirportIata: string
  destinationAirportIata: string
  viaAirportIatas?: string[]
  scheduledDeparture: string
  scheduledArrival: string
  status?: string
}

export interface FieldError {
  field?: string
  message: string
}

export interface PreviewRow {
  rowNumber: number
  isValid: boolean
  originalData: FlightExcelImportRequest
  resolvedData?: any
  errors: FieldError[]
  warnings: string[]
}

export interface ImportPreviewResponse {
  totalRows: number
  validRows: number
  invalidRows: number
  canProceed: boolean
  summary: string
  rows: PreviewRow[]
  globalErrors: string[]
}

export interface ImportResponse {
  success: boolean
  message: string
  totalCount: number
  successCount: number
  failureCount: number
  errors: string[]
}

export interface ExcelImportStats {
  total: number
  valid: number
  invalid: number
  imported: number
  errors: string[]
}

export interface ImportValidationError {
  row: number
  field?: string
  message: string
  value?: any
}

export interface ImportSummary {
  filename: string
  uploadedAt: string
  totalRows: number
  validRows: number
  invalidRows: number
  importedRows: number
  errors: ImportValidationError[]
  warnings: string[]
}