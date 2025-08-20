<template>
  <div class="create-route-view">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>Create New Route</h2>
          <el-button @click="$router.push('/routes')" plain>
            <el-icon><ArrowLeft /></el-icon>
            Back to Routes
          </el-button>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="16">
          <RouteForm
              ref="routeFormRef"
              @submit="handleSubmit"
          />

          <div class="form-actions">
            <el-button @click="$router.push('/routes')">Cancel</el-button>
            <el-button
                type="primary"
                :loading="loading"
                @click="submitForm"
            >
              Create Route
            </el-button>
          </div>
        </el-col>

        <el-col :span="8">
          <el-card shadow="hover" class="help-card">
            <template #header>
              <h4>Route Guidelines</h4>
            </template>

            <div class="help-content">
              <el-alert
                  title="Route Naming"
                  type="info"
                  :closable="false"
                  show-icon
              >
                <p>Route names are auto-generated based on selected airports.</p>
                <p><strong>Direct:</strong> Istanbul-Ankara Direct</p>
                <p><strong>Via:</strong> Istanbul-Adana-Ankara</p>
              </el-alert>

              <div class="help-section">
                <h5>Duration Guidelines</h5>
                <ul>
                  <li>Domestic flights: 60-180 minutes</li>
                  <li>International: 120-900 minutes</li>
                  <li>Consider layover time for connecting flights</li>
                </ul>
              </div>

              <div class="help-section">
                <h5>Via Airports</h5>
                <ul>
                  <li>Select intermediate stops in order</li>
                  <li>Each via airport adds ~30-60 min</li>
                  <li>Maximum 3 via airports recommended</li>
                </ul>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { useRouteStore } from '@/stores/routes'
import RouteForm from '@/components/forms/RouteForm.vue'
import type { RouteRequest } from '@/types/api'

const router = useRouter()
const routeStore = useRouteStore()
const routeFormRef = ref()
const loading = ref(false)

const handleSubmit = async (routeData: RouteRequest) => {  // Tip değiştirin
  loading.value = true
  try {
    await routeStore.createRoute(routeData)
    await routeStore.refreshRoutes()
    ElMessage.success('Route created successfully')
    router.push('/routes')
  } catch (error) {
    ElMessage.error('Failed to create route')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const submitForm = async () => {
  if (routeFormRef.value) {
    await routeFormRef.value.validate()
  }
}
</script>

<style scoped>
.create-route-view {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  color: var(--el-text-color-primary);
}

.form-actions {
  margin-top: 30px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.help-card {
  height: fit-content;
  position: sticky;
  top: 20px;
}

.help-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.help-section h5 {
  margin: 0 0 8px 0;
  color: var(--el-text-color-primary);
}

.help-section ul {
  margin: 0;
  padding-left: 16px;
}

.help-section li {
  margin-bottom: 4px;
  font-size: 14px;
  color: var(--el-text-color-regular);
}

@media (max-width: 1024px) {
  .help-card {
    position: static;
    margin-top: 20px;
  }
}
</style>