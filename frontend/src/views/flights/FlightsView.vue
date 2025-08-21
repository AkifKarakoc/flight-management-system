<template>
  <div class="flights-view">
    <!-- Enhanced Filters Section -->
    <div class="modern-filters glass-effect">
      <div class="filters-hero">
        <div class="filters-title">
          <div class="title-icon">
            <el-icon size="24"><Filter /></el-icon>
          </div>
          <div class="title-text">
            <h2>Flight Filters</h2>
            <p>Refine your search with advanced filtering options</p>
          </div>
        </div>
        <div class="filters-actions">
          <el-button @click="handleClearAllFilters" class="action-btn clear-btn">
            <el-icon><RefreshLeft /></el-icon>
            Clear All
          </el-button>
          <el-button @click="showImportDialog = true" class="action-btn import-btn">
            <el-icon><Upload /></el-icon>
            Import Excel
          </el-button>
          <el-button @click="exportFlights" class="action-btn export-btn" :loading="exporting">
            <el-icon><Download /></el-icon>
            Export Excel
          </el-button>
          <el-button
              @click="applyFilters"
              class="action-btn apply-btn"
              :loading="flightStore.loading"
          >
            <el-icon><Search /></el-icon>
            Apply Filters
          </el-button>
        </div>
      </div>

      <!-- Filter Controls Grid -->
      <div class="filters-grid">
        <div class="filter-group">
          <label class="filter-label">
            <el-icon><Warning /></el-icon>
            Flight Status
          </label>
          <el-select
              v-model="flightStore.filters.status"
              placeholder="Select status"
              clearable
              class="modern-select"
          >
            <el-option
                v-for="option in statusOptions"
                :key="option.value"
                :label="option.label"
                :value="option.value"
            />
          </el-select>
        </div>

        <div class="filter-group">
          <label class="filter-label">
            <el-icon><Calendar /></el-icon>
            Flight Date
          </label>
          <el-date-picker
              v-model="flightStore.filters.date"
              type="date"
              placeholder="Select date"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              clearable
              class="modern-date-picker"
          />
        </div>

        <div class="filter-group">
          <label class="filter-label">
            <el-icon><TrophyBase /></el-icon>
            Airline
          </label>
          <el-select
              v-model="flightStore.filters.airlineId"
              placeholder="Select airline"
              filterable
              clearable
              class="modern-select"
              @focus="loadAirlines"
          >
            <el-option
                v-for="airline in airlines"
                :key="airline.id"
                :label="`${airline.iata} - ${airline.name}`"
                :value="airline.id"
            />
          </el-select>
        </div>

        <div class="filter-group">
          <label class="filter-label">
            <el-icon><Location /></el-icon>
            Origin Airport
          </label>
          <el-select
              v-model="flightStore.filters.originAirportId"
              placeholder="Departure from"
              filterable
              clearable
              class="modern-select"
              @focus="loadAirports"
          >
            <el-option
                v-for="airport in airports"
                :key="airport.id"
                :label="`${airport.iata} - ${airport.city}`"
                :value="airport.id"
            />
          </el-select>
        </div>

        <div class="filter-group">
          <label class="filter-label">
            <el-icon><Position /></el-icon>
            Destination Airport
          </label>
          <el-select
              v-model="flightStore.filters.destinationAirportId"
              placeholder="Arrival at"
              filterable
              clearable
              class="modern-select"
              @focus="loadAirports"
          >
            <el-option
                v-for="airport in airports"
                :key="airport.id"
                :label="`${airport.iata} - ${airport.city}`"
                :value="airport.id"
            />
          </el-select>
        </div>
      </div>

      <!-- Quick Filter Pills -->
      <div class="quick-filters">
        <div class="quick-filters-label">Quick Filters:</div>
        <div class="quick-filter-pills">
          <div class="filter-pill" @click="handleFilterByToday">
            <el-icon><Clock /></el-icon>
            Today
          </div>
          <div class="filter-pill warning" @click="handleFilterByDelayed">
            <el-icon><Warning /></el-icon>
            Delayed
          </div>
          <div class="filter-pill success" @click="handleFilterByStatus('DEPARTED')">
            <el-icon><Promotion /></el-icon>
            Departed
          </div>
          <div class="filter-pill info" @click="handleFilterByStatus('ARRIVED')">
            <el-icon><Check /></el-icon>
            Arrived
          </div>
        </div>
      </div>
    </div>

    <!-- Flights Table -->
    <DataTable
        title="Flights"
        :data="flightStore.flights"
        :loading="flightStore.loading"
        :total-elements="flightStore.pagination.totalElements"
        :current-page="flightStore.pagination.currentPage + 1"
        :page-size="flightStore.pagination.size"
        @create="openCreateDialog"
        @edit="openEditDialog"
        @delete="handleDelete"
        @page-change="handlePageChange"
        @size-change="handleSizeChange"
        @search="handleSearch"
    >
      <el-table-column prop="flightNumber" label="Flight" width="100" />

      <el-table-column label="Airline" width="150">
        <template #default="{ row }">
          <div class="airline-info">
            <el-tag size="small">{{ row.airline.iata }}</el-tag>
            <span class="airline-name">{{ row.airline.name }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Route" min-width="200">
        <template #default="{ row }">
          <FlightRouteDisplay :route="row.route" />
        </template>
      </el-table-column>

      <el-table-column label="Aircraft" width="120">
        <template #default="{ row }">
          <div class="aircraft-info">
            <span class="registration">{{ row.aircraft.registrationNumber }}</span>
            <span class="model">{{ row.aircraft.model }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Departure" width="100">
        <template #default="{ row }">
          {{ formatTime(row.scheduledDeparture) }}
        </template>
      </el-table-column>

      <el-table-column label="Arrival" width="100">
        <template #default="{ row }">
          {{ formatTime(row.scheduledArrival) }}
        </template>
      </el-table-column>

      <el-table-column label="Status" width="100">
        <template #default="{ row }">
          <FlightStatusBadge :status="row.status" />
        </template>
      </el-table-column>

      <el-table-column label="Date" width="110">
        <template #default="{ row }">
          {{ formatDate(row.flightDate) }}
        </template>
      </el-table-column>

      <el-table-column label="Actions" width="180" fixed="right">
        <template #default="{ row }">
          <el-dropdown trigger="click">
            <el-button type="primary" size="small">
              Actions <el-icon><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="openEditDialog(row)">
                  <el-icon><Edit /></el-icon> Edit
                </el-dropdown-item>
                <el-dropdown-item @click="updateStatus(row, 'DELAYED')" :disabled="row.status === 'DELAYED'">
                  <el-icon><Warning /></el-icon> Mark Delayed
                </el-dropdown-item>
                <el-dropdown-item @click="updateStatus(row, 'DEPARTED')" :disabled="row.status === 'DEPARTED'">
                  <el-icon><Promotion /></el-icon> Mark Departed
                </el-dropdown-item>
                <el-dropdown-item @click="updateStatus(row, 'ARRIVED')" :disabled="row.status === 'ARRIVED'">
                  <el-icon><SuccessFilled /></el-icon> Mark Arrived
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleDelete(row)">
                  <el-icon><Delete /></el-icon> Delete
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </el-table-column>
    </DataTable>

    <!-- Create/Edit Dialog -->
    <FormDialog
        :visible="dialogVisible"
        :title="isEdit ? 'Edit Flight' : 'Create Flight'"
        :loading="dialogLoading"
        width="800px"
        @close="closeDialog"
        @submit="handleSubmit"
    >
      <FlightForm
          ref="flightFormRef"
          :flight="selectedFlight"
          @submit="submitForm"
      />
    </FormDialog>
    <!-- Excel Import Dialog -->
    <ExcelImportDialog
        v-model="showImportDialog"
        @imported="handleImportSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ArrowDown, Edit, Warning, Promotion,
  SuccessFilled, Delete, Upload, Download,
  Filter, RefreshLeft, Search, Calendar,
  TrophyBase, Location, Position, Clock, Check
} from '@element-plus/icons-vue'
import { useFlightStore } from '@/stores/flights'
import { useReferenceStore } from '@/stores/reference'
import { useFlightFilters } from '@/composables/useFlightFilters'
import { useExcelImport } from '@/composables/useExcelImport'
import { formatTime, formatDate } from '@/utils/date'
import DataTable from '@/components/common/DataTable.vue'
import FormDialog from '@/components/common/FormDialog.vue'
import FlightForm from '@/components/forms/FlightForm.vue'
import FlightStatusBadge from '@/components/flights/FlightStatusBadge.vue'
import FlightRouteDisplay from '@/components/flights/FlightRouteDisplay.vue'
import ExcelImportDialog from '@/components/excel/ExcelImportDialog.vue'
import type {Flight, Airline, Airport, FlightRequest} from '@/types/api'

const flightStore = useFlightStore()
const referenceStore = useReferenceStore()
const {
  statusOptions,
  filterByStatus,
  filterByToday,
  filterByDelayed,
  clearAllFilters
} = useFlightFilters()

const { exportFlights, exporting } = useExcelImport()

const airlines = ref<Airline[]>([])
const airports = ref<Airport[]>([])
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const selectedFlight = ref<Flight | null>(null)
const flightFormRef = ref()
const showImportDialog = ref(false)

const loadAirlines = async () => {
  if (airlines.value.length === 0) {
    airlines.value = await referenceStore.loadAirlines()
  }
}

const loadAirports = async () => {
  if (airports.value.length === 0) {
    airports.value = await referenceStore.loadAirports()
  }
}

const handlePageChange = (page: number) => {
  flightStore.loadFlights(page - 1, flightStore.pagination.size)
}

const handleSizeChange = (size: number) => {
  flightStore.loadFlights(0, size)
}

const handleSearch = (query: string) => {
  const filtered = flightStore.searchFlights(query)
  // For demo purposes, update the flights array
  // In real implementation, you might want to call API with search params
}

const openCreateDialog = () => {
  isEdit.value = false
  selectedFlight.value = null
  dialogVisible.value = true
}

const openEditDialog = (flight: Flight) => {
  isEdit.value = true
  selectedFlight.value = flight
  dialogVisible.value = true
}

const closeDialog = () => {
  dialogVisible.value = false
  selectedFlight.value = null
}

const handleSubmit = async () => {
  if (flightFormRef.value) {
    await flightFormRef.value.validate()
  }
}

// frontend/src/views/flights/FlightsView.vue

const submitForm = async (flightData: Partial<Flight>) => {
  dialogLoading.value = true
  try {
    const flightRequest: FlightRequest = {
      routeId: flightData.route?.id ?? 0,
      flightNumber: flightData.flightNumber ?? '', // Zorunlu ve doğru tipte olmalı
      airlineId: flightData.airline?.id ?? 0,
      aircraftId: flightData.aircraft?.id ?? 0,
      scheduledDeparture: flightData.scheduledDeparture ?? '',
      scheduledArrival: flightData.scheduledArrival ?? '',
      status: flightData.status ?? 'SCHEDULED',
      // Diğer zorunlu alanları da ekle
    }

    if (isEdit.value && selectedFlight.value) {
      await flightStore.updateFlight(selectedFlight.value.id, flightRequest)
      await flightStore.refreshFlights()
      ElMessage.success('Flight updated successfully')
    } else {
      await flightStore.createFlight(flightRequest)
      await flightStore.refreshFlights()
      ElMessage.success('Flight created successfully')
    }

    closeDialog()
    await flightStore.loadFlights(flightStore.pagination.currentPage, flightStore.pagination.size)
  } catch (error) {
    ElMessage.error('Failed to save flight')
    console.error(error)
  } finally {
    dialogLoading.value = false
  }
}

const handleDelete = async (flight: Flight) => {
  try {
    await flightStore.deleteFlight(flight.id)
    ElMessage.success('Flight deleted successfully')
    await flightStore.loadFlights(flightStore.pagination.currentPage, flightStore.pagination.size)
  } catch (error) {
    ElMessage.error('Failed to delete flight')
    console.error(error)
  }
}

const updateStatus = async (flight: Flight, status: string) => {
  try {
    await flightStore.updateFlightStatus(flight.id, status)
    ElMessage.success(`Flight status updated to ${status}`)
  } catch (error) {
    ElMessage.error('Failed to update flight status')
    console.error(error)
  }
}

const handleImportSuccess = () => {
  ElMessage.success('Flights imported successfully')
  flightStore.loadFlights(flightStore.pagination.currentPage, flightStore.pagination.size)
}

// Enhanced filter methods
const applyFilters = async () => {
  await flightStore.applyFilters()
  ElMessage.success('Filters applied successfully')
}

const handleFilterByToday = () => {
  filterByToday()
  applyFilters()
}

const handleFilterByDelayed = () => {
  filterByDelayed()  
  applyFilters()
}

const handleFilterByStatus = (status: string) => {
  filterByStatus(status)
  applyFilters()
}

const handleClearAllFilters = () => {
  clearAllFilters()
  flightStore.loadFlights()
  ElMessage.info('All filters cleared')
}

onMounted(() => {
  flightStore.loadFlights()
  loadAirlines()
  loadAirports()
})
</script>

<style scoped>
.flights-view {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xl);
  padding: 0;
}

.modern-filters {
  border-radius: var(--radius-xl);
  padding: var(--spacing-2xl);
  margin-bottom: var(--spacing-xl);
  animation: slideUp 0.6s ease-out;
}

.filters-hero {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-xl);
}

.filters-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
}

.title-icon {
  width: 60px;
  height: 60px;
  background: var(--primary-gradient);
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: var(--shadow-md);
}

.title-text h2 {
  margin: 0 0 var(--spacing-xs) 0;
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
}

.title-text p {
  margin: 0;
  color: var(--text-secondary);
  font-size: 14px;
}

.filters-actions {
  display: flex;
  gap: var(--spacing-sm);
  flex-wrap: wrap;
}

.action-btn {
  border-radius: var(--radius-md);
  font-weight: 600;
  padding: 12px 20px;
  border: none;
  transition: all var(--transition-normal);
  box-shadow: var(--shadow-sm);
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.clear-btn {
  background: #f3f4f6;
  color: #6b7280;
}

.clear-btn:hover {
  background: #e5e7eb;
  color: #374151;
}

.import-btn {
  background: var(--success-gradient);
  color: white;
}

.export-btn {
  background: var(--warning-gradient);
  color: white;
}

.apply-btn {
  background: var(--primary-gradient);
  color: white;
}

.filters-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.filter-label {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
}



.quick-filters {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  padding-top: var(--spacing-lg);
  border-top: 1px solid #e5e7eb;
}

.quick-filters-label {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 14px;
}

.quick-filter-pills {
  display: flex;
  gap: var(--spacing-sm);
  flex-wrap: wrap;
}

.filter-pill {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: 8px 16px;
  background: #f3f4f6;
  border: 1px solid #e5e7eb;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  color: #6b7280;
  cursor: pointer;
  transition: all var(--transition-normal);
}

.filter-pill:hover {
  background: white;
  border-color: #667eea;
  color: #667eea;
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.filter-pill.warning {
  background: rgba(251, 191, 36, 0.1);
  border-color: #fbbf24;
  color: #d97706;
}

.filter-pill.warning:hover {
  background: rgba(251, 191, 36, 0.2);
  transform: translateY(-1px);
}

.filter-pill.success {
  background: rgba(34, 197, 94, 0.1);
  border-color: #22c55e;
  color: #059669;
}

.filter-pill.success:hover {
  background: rgba(34, 197, 94, 0.2);
  transform: translateY(-1px);
}

.filter-pill.info {
  background: rgba(6, 182, 212, 0.1);
  border-color: #06b6d4;
  color: #0891b2;
}

.filter-pill.info:hover {
  background: rgba(6, 182, 212, 0.2);
  transform: translateY(-1px);
}

.airline-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.airline-name {
  font-size: 12px;
  color: var(--text-secondary);
}

.aircraft-info {
  display: flex;
  flex-direction: column;
}

.registration {
  font-weight: 500;
  font-size: 14px;
}

.model {
  font-size: 12px;
  color: var(--text-secondary);
}

@media (max-width: 1200px) {
  .filters-grid {
    grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  }
}

@media (max-width: 768px) {
  .modern-filters {
    padding: var(--spacing-lg);
  }
  
  .filters-hero {
    flex-direction: column;
    gap: var(--spacing-lg);
    text-align: center;
  }
  
  .title-text h2 {
    font-size: 24px;
  }
  
  .filters-actions {
    width: 100%;
    justify-content: center;
  }
  
  .action-btn {
    padding: 10px 16px;
    font-size: 13px;
  }
  
  .filters-grid {
    grid-template-columns: 1fr;
    gap: var(--spacing-md);
  }
  
  .quick-filters {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-md);
  }
  
  .quick-filter-pills {
    overflow-x: auto;
    padding-bottom: var(--spacing-sm);
    width: 100%;
  }
}

@media (max-width: 480px) {
  .modern-filters {
    padding: var(--spacing-md);
  }
  
  .title-icon {
    width: 48px;
    height: 48px;
  }
  
  .title-text h2 {
    font-size: 20px;
  }
  
  .filters-actions {
    flex-direction: column;
    width: 100%;
  }
  
  .action-btn {
    width: 100%;
  }
}
</style>