<template>
  <div class="routes-view">
    <DataTable
        title="Routes"
        :data="routes"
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
        :can-write="canWriteOperations"
    >
      <el-table-column prop="name" label="Name" min-width="200" />

      <el-table-column label="Route" min-width="250">
        <template #default="{ row }">
          <div class="route-info">
            <span class="airport">{{ row.originAirport.iata }}</span>
            <el-icon class="route-arrow"><Right /></el-icon>
            <span v-if="row.viaAirports.length > 0" class="via-airports">
              <span v-for="(via, index) in row.viaAirports" :key="via.id">
                {{ via.iata }}<el-icon v-if="index < row.viaAirports.length - 1" class="route-arrow"><Right /></el-icon>
              </span>
              <el-icon class="route-arrow"><Right /></el-icon>
            </span>
            <span class="airport">{{ row.destinationAirport.iata }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Type" width="100">
        <template #default="{ row }">
          <el-tag :type="row.isDirectRoute ? 'success' : 'info'" size="small">
            {{ row.isDirectRoute ? 'Direct' : 'Connect' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="Duration" width="100">
        <template #default="{ row }">
          {{ formatDuration(row.estimatedDuration) }}
        </template>
      </el-table-column>

      <el-table-column label="Flights" width="80">
        <template #default="{ row }">
          <el-text type="primary">{{ row.flightCount }}</el-text>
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
        :title="isEdit ? 'Edit Route' : 'Create Route'"
        :loading="dialogLoading"
        width="600px"
        @close="closeDialog"
        @submit="handleSubmit"
    >
      <RouteForm
          ref="routeFormRef"
          :route="selectedRoute"
          @submit="submitForm"
      />
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Right } from '@element-plus/icons-vue'
import { routeApi } from '@/api/routes'
import { useRouteStore } from '@/stores/routes'
import DataTable from '@/components/common/DataTable.vue'
import FormDialog from '@/components/common/FormDialog.vue'
import RouteForm from '@/components/forms/RouteForm.vue'
import type { Route, RouteRequest } from '@/types/api'
import { useReferenceStore } from '@/stores/reference'
import { usePermissions } from '@/composables/usePermissions'
import { getErrorMessage } from '@/utils/error'

const referenceStore = useReferenceStore()
const { canWriteOperations } = usePermissions()
const routeStore = useRouteStore()
const routes = ref<Route[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const selectedRoute = ref<Route | null>(null)
const routeFormRef = ref()

const pagination = ref({
  totalElements: 0,
  totalPages: 0,
  currentPage: 0,
  size: 20
})

const loadRoutes = async (page = 0, size = 20, search = '') => {
  loading.value = true
  try {
    let response
    if (search) {
      const searchResults = await routeStore.searchRoutes(search)
      routes.value = searchResults
      pagination.value = {
        totalElements: searchResults.length,
        totalPages: 1,
        currentPage: 0,
        size: searchResults.length
      }
    } else {
      response = await routeStore.loadRoutes(page, size)
      routes.value = routeStore.routes
      pagination.value = routeStore.pagination
    }
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to load routes'))
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page: number) => {
  loadRoutes(page - 1, pagination.value.size)
}

const handleSizeChange = (size: number) => {
  loadRoutes(0, size)
}

const handleSearch = (query: string) => {
  loadRoutes(0, pagination.value.size, query)
}

const openCreateDialog = () => {
  isEdit.value = false
  selectedRoute.value = null
  dialogVisible.value = true
}

const openEditDialog = (route: Route) => {
  isEdit.value = true
  selectedRoute.value = route
  dialogVisible.value = true
}

const closeDialog = () => {
  dialogVisible.value = false
  selectedRoute.value = null
}

const handleSubmit = async () => {
  if (routeFormRef.value) {
    await routeFormRef.value.validate()
  }
}

const submitForm = async (routeData: RouteRequest) => {
  dialogLoading.value = true
  try {await referenceStore.refreshAirports()
    if (isEdit.value && selectedRoute.value) {
      await routeStore.updateRoute(selectedRoute.value.id, routeData)
      await routeStore.refreshRoutes()
      ElMessage.success('Route updated successfully')
    } else {
      await routeStore.createRoute(routeData)
      await routeStore.refreshRoutes()
      ElMessage.success('Route created successfully')
    }

    closeDialog()
    loadRoutes(pagination.value.currentPage, pagination.value.size)
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to save route'))
    console.error(error)
  } finally {
    dialogLoading.value = false
  }
}

const handleDelete = async (route: Route) => {
  try {
    await routeStore.deleteRoute(route.id)
    ElMessage.success('Route deleted successfully')
    loadRoutes(pagination.value.currentPage, pagination.value.size)
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to delete route'))
    console.error(error)
  }
}

const formatDuration = (minutes: number): string => {
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return hours > 0 ? `${hours}h ${mins}m` : `${mins}m`
}

onMounted(() => {
  loadRoutes()
})
</script>

<style scoped>
.routes-view {
  padding: 20px;
}

.route-info {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: wrap;
}

.airport {
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.via-airports {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--el-text-color-secondary);
}

.route-arrow {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>