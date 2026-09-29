<template>
  <div class="airlines-view">
    <DataTable
        title="Airlines"
        :data="airlines"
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
      <el-table-column prop="country" label="Country" width="120" />
      <el-table-column label="Logo" width="80">
        <template #default="{ row }">
          <img v-if="row.logo" :src="row.logo" alt="Logo" style="height: 24px; max-width: 60px;" />
          <span v-else class="no-logo">No logo</span>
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
        :title="isEdit ? 'Edit Airline' : 'Create Airline'"
        :loading="dialogLoading"
        @close="closeDialog"
        @submit="handleSubmit"
    >
      <AirlineForm
          ref="airlineFormRef"
          :airline="selectedAirline"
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
import AirlineForm from '@/components/forms/AirlineForm.vue'
import type { Airline, AirlineRequest } from '@/types/api'
import { useReferenceStore } from '@/stores/reference'
import { usePermissions } from '@/composables/usePermissions'
import { getErrorMessage } from '@/utils/error'

const referenceStore = useReferenceStore()
const { canWriteReference } = usePermissions()
const airlines = ref<Airline[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const selectedAirline = ref<Airline | null>(null)
const airlineFormRef = ref()

const pagination = ref({
  totalElements: 0,
  totalPages: 0,
  currentPage: 0,
  size: 20
})

const loadAirlines = async (page = 0, size = 20, search = '') => {
  loading.value = true
  try {
    let response
    if (search) {
      response = await referenceApi.searchAirlines(search)
      airlines.value = response.data
      pagination.value = {
        totalElements: response.data.length,
        totalPages: 1,
        currentPage: 0,
        size: response.data.length
      }
    } else {
      response = await referenceApi.getAirlines({ page, size })
      airlines.value = response.data.content
      pagination.value = {
        totalElements: response.data.totalElements,
        totalPages: response.data.totalPages,
        currentPage: response.data.number,
        size: response.data.size
      }
    }
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to load airlines'))
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page: number) => {
  loadAirlines(page - 1, pagination.value.size)
}

const handleSizeChange = (size: number) => {
  loadAirlines(0, size)
}

const handleSearch = (query: string) => {
  loadAirlines(0, pagination.value.size, query)
}

const openCreateDialog = () => {
  isEdit.value = false
  selectedAirline.value = null
  dialogVisible.value = true
}

const openEditDialog = (airline: Airline) => {
  isEdit.value = true
  selectedAirline.value = airline
  dialogVisible.value = true
}

const closeDialog = () => {
  dialogVisible.value = false
  selectedAirline.value = null
}

const handleSubmit = async () => {
  if (airlineFormRef.value) {
    await airlineFormRef.value.validate()
  }
}

const submitForm = async (airlineData: AirlineRequest) => {
  dialogLoading.value = true
  try {
    if (isEdit.value && selectedAirline.value) {
      await referenceApi.updateAirline(selectedAirline.value.id, airlineData)
      await referenceStore.refreshAirlines()
      ElMessage.success('Airline updated successfully')
    } else {
      await referenceApi.createAirline(airlineData)
      await referenceStore.refreshAirlines()
      ElMessage.success('Airline created successfully')
    }

    closeDialog()
    loadAirlines(pagination.value.currentPage, pagination.value.size)
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to save airline'))
    console.error(error)
  } finally {
    dialogLoading.value = false
  }
}

const handleDelete = async (airline: Airline) => {
  try {
    await referenceApi.deleteAirline(airline.id)
    ElMessage.success('Airline deleted successfully')
    loadAirlines(pagination.value.currentPage, pagination.value.size)
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to delete airline'))
    console.error(error)
  }
}

onMounted(() => {
  loadAirlines()
})
</script>

<style scoped>
.airlines-view {
  padding: 20px;
}

.no-logo {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>