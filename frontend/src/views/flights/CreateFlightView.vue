<template>
  <div class="create-flight-view">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>Create New Flight</h2>
          <el-button @click="$router.push('/flights')" plain>
            <el-icon><ArrowLeft /></el-icon>
            Back to Flights
          </el-button>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="16">
          <FlightForm
              ref="flightFormRef"
              @submit="handleSubmit"
          />

          <div class="form-actions">
            <el-button @click="$router.push('/flights')">Cancel</el-button>
            <el-button
                type="primary"
                :loading="loading"
                @click="submitForm"
            >
              Create Flight
            </el-button>
          </div>
        </el-col>

        <el-col :span="8">
          <div class="help-section">
            <el-card shadow="hover" class="help-card">
              <template #header>
                <h4>Flight Creation Guidelines</h4>
              </template>

              <div class="help-content">
                <el-alert
                    title="Flight Number Format"
                    type="info"
                    :closable="false"
                    show-icon
                >
                  <p>Use airline IATA code + numbers</p>
                  <p><strong>Examples:</strong> TK001, PC1234, XQ567</p>
                </el-alert>

                <div class="guideline-section">
                  <h5>Time Planning</h5>
                  <ul>
                    <li>Use 24-hour format (HH:MM)</li>
                    <li>Consider route duration</li>
                    <li>Account for time zone differences</li>
                    <li>Leave buffer time for connections</li>
                  </ul>
                </div>

                <div class="guideline-section">
                  <h5>Status Guidelines</h5>
                  <ul>
                    <li><strong>Scheduled:</strong> Default for new flights</li>
                    <li><strong>Delayed:</strong> Behind schedule</li>
                    <li><strong>Departed:</strong> Left origin airport</li>
                    <li><strong>En Route:</strong> Currently flying</li>
                  </ul>
                </div>

                <div class="guideline-section">
                  <h5>Aircraft Assignment</h5>
                  <ul>
                    <li>Aircraft must belong to selected airline</li>
                    <li>Check aircraft availability</li>
                    <li>Consider passenger capacity</li>
                    <li>Verify aircraft is active</li>
                  </ul>
                </div>
              </div>
            </el-card>

            <!-- Quick Stats -->
            <el-card shadow="hover" class="stats-card">
              <template #header>
                <h4>Today's Flight Stats</h4>
              </template>

              <div class="stats-grid">
                <div class="stat-item">
                  <span class="stat-value">{{ todayStats.total }}</span>
                  <span class="stat-label">Total Flights</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">{{ todayStats.scheduled }}</span>
                  <span class="stat-label">Scheduled</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">{{ todayStats.departed }}</span>
                  <span class="stat-label">Departed</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">{{ todayStats.delayed }}</span>
                  <span class="stat-label">Delayed</span>
                </div>
              </div>
            </el-card>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { useFlightStore } from '@/stores/flights'
import { useDashboardStore } from '@/stores/dashboard'
import FlightForm from '@/components/forms/FlightForm.vue'
import type {Flight, FlightRequest} from '@/types/api'

const router = useRouter()
const flightStore = useFlightStore()
const dashboardStore = useDashboardStore()
const flightFormRef = ref()
const loading = ref(false)

const todayStats = computed(() => {
  const today = dashboardStore.todaysFlights
  return {
    total: today.length,
    scheduled: today.filter(f => f.status === 'SCHEDULED').length,
    departed: today.filter(f => f.status === 'DEPARTED').length,
    delayed: today.filter(f => f.isDelayed).length
  }
})

const handleSubmit = async (flightData: FlightRequest) => {
  loading.value = true
  try {
    // Check if flight number already exists for the date
    const flightDate = flightData.scheduledDeparture.split('T')[0] // ISO datetime'dan date çıkar
    const exists = await flightStore.checkFlightExists(
        flightData.flightNumber,
        flightDate
    )

    if (exists) {
      ElMessage.warning('Flight number already exists for this date')
      return
    }

    await flightStore.createFlight(flightData)
    await flightStore.refreshFlights()
    ElMessage.success('Flight created successfully')
    router.push('/flights')
  } catch (error: any) {
    console.error('Create flight error:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('Failed to create flight')
    }
  } finally {
    loading.value = false
  }
}

const submitForm = async () => {
  if (flightFormRef.value) {
    await flightFormRef.value.validate()
  }
}

onMounted(() => {
  // Load today's stats for the sidebar
  dashboardStore.loadDashboardData()
})
</script>

<style scoped>
.create-flight-view {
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
  padding-top: 20px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.help-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: sticky;
  top: 20px;
}

.help-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.guideline-section h5 {
  margin: 0 0 8px 0;
  color: var(--el-text-color-primary);
  font-size: 14px;
}

.guideline-section ul {
  margin: 0;
  padding-left: 16px;
}

.guideline-section li {
  margin-bottom: 4px;
  font-size: 13px;
  color: var(--el-text-color-regular);
  line-height: 1.4;
}

.stats-card {
  margin-top: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.stat-item {
  text-align: center;
  padding: 12px;
  background: var(--el-bg-color-page);
  border-radius: 6px;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: var(--el-color-primary);
  line-height: 1;
}

.stat-label {
  display: block;
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}

@media (max-width: 1024px) {
  .help-section {
    position: static;
    margin-top: 20px;
  }

  .create-flight-view {
    padding: 16px;
  }
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .stats-grid {
    grid-template-columns: 1fr 1fr;
  }
}
</style>