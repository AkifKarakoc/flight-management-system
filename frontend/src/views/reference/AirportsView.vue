<template>
  <div class="airports-view">
    <DataTable
        title="Airports"
        :data="airports"
        :loading="loading"
        :total-elements="pagination.totalElements"
        :current-page="pagination.currentPage + 1"
        :page-size="pagination.size"
        @create="openCreateDialog"
        @edit="openEditDialog"
        @delete="handleDelete"
        @page-change="handlePageChange"
        @size-change="handleSizeChange"
        @search="handleSearch"
        :can-write="canWriteReference"
    >
      <el-table-column prop="iata" label="IATA" width="80" />
      <el-table-column prop="icao" label="ICAO" width="90" />
      <el-table-column prop="name" label="Name" min-width="200" />
      <el-table-column prop="city" label="City" width="120" />
      <el-table-column prop="country" label="Country" width="120" />
      <el-table-column label="Type" width="120">
        <template #default="{ row }">
          <el-tag :type="getTypeTagType(row.type)" size="small">
            {{ formatType(row.type) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Status" width="80">
        <template #default="{ row }">
          <el-tag :type="row.active ? 'success' : 'danger'" size="small">
            {{ row.active ? 'Active' : 'Inactive' }}
          </el-tag>
        </template>
      </el-table-column>
    </DataTable>

    <!-- Create/Edit Dialog -->
    <FormDialog
        :visible="dialogVisible"
        :title="isEdit ? 'Edit Airport' : 'Create Airport'"
        :loading="dialogLoading"
        @close="closeDialog"
        @submit="handleSubmit"
    >
      <AirportForm
          ref="airportFormRef"
          :airport="selectedAirport"
          @submit="submitForm"
      />
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { referenceApi } from '@/api/reference'
import { usePagination } from '@/composables/usePagination'
import DataTable from '@/components/common/DataTable.vue'
import FormDialog from '@/components/common/FormDialog.vue'
import AirportForm from '@/components/forms/AirportForm.vue'
import type { Airport, AirportRequest } from '@/types/api'
import { useReferenceStore } from '@/stores/reference'
import { usePermissions } from '@/composables/usePermissions'
import { getErrorMessage } from '@/utils/error'

const referenceStore = useReferenceStore()
const { canWriteReference } = usePermissions()
const airports = ref<Airport[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const selectedAirport = ref<Airport | null>(null)
const airportFormRef = ref()

const {
  currentPage,
  pageSize,
  total,
  handlePageChange: onPageChange,
  handleSizeChange: onSizeChange
} = usePagination()

const pagination = ref({
  totalElements: 0,
  totalPages: 0,
  currentPage: 0,
  size: 20
})

const loadAirports = async (page = 0, size = 20, search = '') => {
  loading.value = true
  try {
    let response
    if (search) {
      response = await referenceApi.searchAirports(search)
      airports.value = response.data
      pagination.value = {
        totalElements: response.data.length,
        totalPages: 1,
        currentPage: 0,
        size: response.data.length
      }
    } else {
      response = await referenceApi.getAirports({ page, size })
      airports.value = response.data.content
      pagination.value = {
        totalElements: response.data.totalElements,
        totalPages: response.data.totalPages,
        currentPage: response.data.number,
        size: response.data.size
      }
    }
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to load airports'))
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page: number) => {
  loadAirports(page - 1, pagination.value.size)
}

const handleSizeChange = (size: number) => {
  loadAirports(0, size)
}

const handleSearch = (query: string) => {
  loadAirports(0, pagination.value.size, query)
}

const openCreateDialog = () => {
  isEdit.value = false
  selectedAirport.value = null
  dialogVisible.value = true
}

const openEditDialog = (airport: Airport) => {
  isEdit.value = true
  selectedAirport.value = airport
  dialogVisible.value = true
}

const closeDialog = () => {
  dialogVisible.value = false
  selectedAirport.value = null
}

const handleSubmit = async () => {
  if (airportFormRef.value) {
    await airportFormRef.value.validate()
  }
}

const submitForm = async (airportData: AirportRequest) => {
  dialogLoading.value = true
  try {
    if (isEdit.value && selectedAirport.value) {
      await referenceApi.updateAirport(selectedAirport.value.id, airportData)
      await referenceStore.refreshAirports()
      ElMessage.success('Airport updated successfully')
    } else {
      await referenceApi.createAirport(airportData)
      await referenceStore.refreshAirports()
      ElMessage.success('Airport created successfully')
    }

    closeDialog()
    loadAirports(pagination.value.currentPage, pagination.value.size)
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to save airport'))
    console.error(error)
  } finally {
    dialogLoading.value = false
  }
}

const handleDelete = async (airport: Airport) => {
  try {
    await referenceApi.deleteAirport(airport.id)
    ElMessage.success('Airport deleted successfully')
    loadAirports(pagination.value.currentPage, pagination.value.size)
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to delete airport'))
    console.error(error)
  }
}

const getTypeTagType = (type: string) => {
  switch (type) {
    case 'INTERNATIONAL': return 'primary'
    case 'DOMESTIC': return 'success'
    case 'MILITARY': return 'warning'
    case 'CARGO_HUB': return 'info'
    default: return ''
  }
}

const formatType = (type: string) => {
  return type.replace(/_/g, ' ').toLowerCase()
      .replace(/\b\w/g, l => l.toUpperCase())
}

onMounted(() => {
  loadAirports()
})
</script>

<style scoped>
.airports-view {
  padding: 20px;
}
</style>