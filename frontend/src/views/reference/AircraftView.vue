<template>
  <div class="aircraft-view">
    <DataTable
        title="Aircraft"
        :data="aircraft"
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
      <el-table-column prop="registrationNumber" label="Registration" width="120" />
      <el-table-column prop="model" label="Model" width="100" />
      <el-table-column prop="capacity" label="Capacity" width="90" />
      <el-table-column label="Airline" min-width="200">
        <template #default="{ row }">
          <div class="airline-info" v-if="row.airline">
            <el-tag size="small">{{ row.airline.iata }}</el-tag>
            <span class="airline-name">{{ row.airline.name }}</span>
          </div>
          <span v-else class="no-airline">No airline assigned</span>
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
        :title="isEdit ? 'Edit Aircraft' : 'Create Aircraft'"
        :loading="dialogLoading"
        @close="closeDialog"
        @submit="handleSubmit"
    >
      <AircraftForm
          ref="aircraftFormRef"
          :aircraft="selectedAircraft"
          @submit="submitForm"
      />
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { referenceApi } from '@/api/reference'
import DataTable from '@/components/common/DataTable.vue'
import FormDialog from '@/components/common/FormDialog.vue'
import AircraftForm from '@/components/forms/AircraftForm.vue'
import type { Aircraft, AircraftRequest } from '@/types/api'
import { usePermissions } from '@/composables/usePermissions'
import { getErrorMessage } from '@/utils/error'

const { canWriteReference } = usePermissions()
const aircraft = ref<Aircraft[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const selectedAircraft = ref<Aircraft | null>(null)
const aircraftFormRef = ref()

const pagination = ref({
  totalElements: 0,
  totalPages: 0,
  currentPage: 0,
  size: 20
})

const loadAircraft = async (page = 0, size = 20, search = '') => {
  loading.value = true
  try {
    const response = await referenceApi.getAircraft({ page, size })
    aircraft.value = response.data.content
    pagination.value = {
      totalElements: response.data.totalElements,
      totalPages: response.data.totalPages,
      currentPage: response.data.number,
      size: response.data.size
    }
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to load aircraft'))
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page: number) => {
  loadAircraft(page - 1, pagination.value.size)
}

const handleSizeChange = (size: number) => {
  loadAircraft(0, size)
}

const handleSearch = (query: string) => {
  if (query) {
    // Filter by registration number
    const filtered = aircraft.value.filter(a =>
        a.registrationNumber.toLowerCase().includes(query.toLowerCase()) ||
        a.model.toLowerCase().includes(query.toLowerCase()) ||
        a.airline.name.toLowerCase().includes(query.toLowerCase())
    )
    aircraft.value = filtered
  } else {
    loadAircraft(pagination.value.currentPage, pagination.value.size)
  }
}

const openCreateDialog = () => {
  isEdit.value = false
  selectedAircraft.value = null
  dialogVisible.value = true
}

const openEditDialog = (aircraftItem: Aircraft) => {
  isEdit.value = true
  selectedAircraft.value = aircraftItem
  dialogVisible.value = true
}

const closeDialog = () => {
  dialogVisible.value = false
  selectedAircraft.value = null
}

const handleSubmit = async () => {
  if (aircraftFormRef.value) {
    await aircraftFormRef.value.validate()
  }
}

const submitForm = async (aircraftData: AircraftRequest) => {
  dialogLoading.value = true
  try {
    if (isEdit.value && selectedAircraft.value) {
      await referenceApi.updateAircraft(selectedAircraft.value.id, aircraftData)
      ElMessage.success('Aircraft updated successfully')
    } else {
      await referenceApi.createAircraft(aircraftData)
      ElMessage.success('Aircraft created successfully')
    }

    closeDialog()
    loadAircraft(pagination.value.currentPage, pagination.value.size)
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to save aircraft'))
    console.error(error)
  } finally {
    dialogLoading.value = false
  }
}

const handleDelete = async (aircraftItem: Aircraft) => {
  try {
    await referenceApi.deleteAircraft(aircraftItem.id)
    ElMessage.success('Aircraft deleted successfully')
    loadAircraft(pagination.value.currentPage, pagination.value.size)
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to delete aircraft'))
    console.error(error)
  }
}

onMounted(() => {
  loadAircraft()
})
</script>

<style scoped>
.aircraft-view {
  padding: 20px;
}

.airline-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.airline-name {
  font-size: 14px;
  color: var(--el-text-color-primary);
}

.no-airline {
  color: var(--el-text-color-secondary);
  font-style: italic;
}
</style>