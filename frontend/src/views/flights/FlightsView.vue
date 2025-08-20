<template>
  <div class="flights-view">
    <!-- Filters Section -->
    <el-card class="filters-card" shadow="hover">
      <div class="filters-header">
        <h4>Flight Filters</h4>
        <div class="filter-actions">
          <el-button @click="clearAllFilters" size="small" plain>Clear All</el-button>
          <el-button @click="showImportDialog = true" size="small" type="success">
            <el-icon><Upload /></el-icon>
            Import Excel
          </el-button>
          <el-button @click="exportFlights" size="small" type="warning" :loading="exporting">
            <el-icon><Download /></el-icon>
            Export Excel
          </el-button>
          <el-button
              type="primary"
              @click="flightStore.applyFilters()"
              size="small"
          >
            Apply Filters
          </el-button>
        </div>
      </div>

      <el-row :gutter="16">
        <el-col :xs="24" :sm="12" :md="6">
          <el-select
              v-model="flightStore.filters.status"
              placeholder="Flight Status"
              clearable
          >
            <el-option
                v-for="option in statusOptions"
                :key="option.value"
                :label="option.label"
                :value="option.value"
            />
          </el-select>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-date-picker
              v-model="flightStore.filters.date"
              type="date"
              placeholder="Flight Date"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              clearable
          />
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-select
              v-model="flightStore.filters.airlineId"
              placeholder="Airline"
              filterable
              clearable
              @focus="loadAirlines"
          >
            <el-option
                v-for="airline in airlines"
                :key="airline.id"
                :label="`${airline.iata} - ${airline.name}`"
                :value="airline.id"
            />
          </el-select>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-select
              v-model="flightStore.filters.originAirportId"
              placeholder="Origin Airport"
              filterable
              clearable
              @focus="loadAirports"
          >
            <el-option
                v-for="airport in airports"
                :key="airport.id"
                :label="`${airport.iata} - ${airport.city}`"
                :value="airport.id"
            />
          </el-select>
        </el-col>
      </el-row>

      <!-- Quick Filters -->
      <div class="quick-filters">
        <el-button-group>
          <el-button @click="filterByToday" size="small">Today</el-button>
          <el-button @click="filterByDelayed" size="small">Delayed</el-button>
          <el-button @click="filterByStatus('DEPARTED')" size="small">Departed</el-button>
          <el-button @click="filterByStatus('ARRIVED')" size="small">Arrived</el-button>
        </el-button-group>
      </div>
    </el-card>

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
  SuccessFilled, Delete, Upload, Download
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
import type { Flight, Airline, Airport } from '@/types/api'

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

const submitForm = async (flightData: Partial<Flight>) => {
  dialogLoading.value = true
  try {
    if (isEdit.value && selectedFlight.value) {
      await flightStore.updateFlight(selectedFlight.value.id, flightData)
      await flightStore.refreshFlights()
      ElMessage.success('Flight updated successfully')
    } else {
      await flightStore.createFlight(flightData)
      await flightStore.refreshFlights()
      ElMessage.success('Flight created successfully')
    }

    closeDialog()
    flightStore.loadFlights(flightStore.pagination.currentPage, flightStore.pagination.size)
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
    flightStore.loadFlights(flightStore.pagination.currentPage, flightStore.pagination.size)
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

onMounted(() => {
  flightStore.loadFlights()
  loadAirlines()
  loadAirports()
})
</script>

<style scoped>
.flights-view {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filters-card {
  margin-bottom: 20px;
}

.filters-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.filters-header h4 {
  margin: 0;
}

.filter-actions {
  display: flex;
  gap: 8px;
}

.quick-filters {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.airline-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.airline-name {
  font-size: 12px;
  color: var(--el-text-color-secondary);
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
  color: var(--el-text-color-secondary);
}

@media (max-width: 768px) {
  .filters-header {
    flex-direction: column;
    gap: 12px;
  }

  .quick-filters {
    overflow-x: auto;
  }
}
</style>