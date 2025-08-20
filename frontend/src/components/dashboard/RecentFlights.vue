<template>
  <el-card class="recent-flights" shadow="hover">
    <template #header>
      <div class="card-header">
        <h3>Recent Flights</h3>
        <el-button type="primary" plain @click="$router.push('/flights')">
          View All
        </el-button>
      </div>
    </template>

    <el-table :data="flights" v-loading="loading" stripe>
      <el-table-column prop="flightNumber" label="Flight" width="100" />

      <el-table-column label="Airline" width="120">
        <template #default="{ row }">
          <div class="airline-info">
            <el-tag size="small">{{ row.airline.iata }}</el-tag>
            <span class="airline-name">{{ row.airline.name }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Route" min-width="200">
        <template #default="{ row }">
          <div class="route-info">
            <span class="airport">{{ row.route.originAirport.iata }}</span>
            <el-icon class="route-arrow"><Right /></el-icon>
            <span class="airport">{{ row.route.destinationAirport.iata }}</span>
            <el-tag v-if="!row.route.isDirectRoute" size="small" type="info" class="via-tag">
              +{{ row.route.segmentCount - 1 }}
            </el-tag>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Departure" width="120">
        <template #default="{ row }">
          {{ formatTime(row.scheduledDeparture) }}
        </template>
      </el-table-column>

      <el-table-column label="Status" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)" size="small">
            {{ row.status }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="flights.length === 0 && !loading" class="empty-state">
      <el-empty description="No recent flights" :image-size="80" />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { Right } from '@element-plus/icons-vue'
import { formatTime } from '@/utils/date'
import type { Flight } from '@/types/api'

interface Props {
  flights: Flight[]
  loading?: boolean
}

withDefaults(defineProps<Props>(), {
  loading: false
})

const getStatusType = (status: string) => {
  switch (status) {
    case 'SCHEDULED': return ''
    case 'DEPARTED': return 'success'
    case 'ARRIVED': return 'success'
    case 'DELAYED': return 'warning'
    case 'CANCELLED': return 'danger'
    default: return 'info'
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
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

.route-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.airport {
  font-weight: 500;
}

.route-arrow {
  color: var(--el-text-color-secondary);
}

.via-tag {
  margin-left: 4px;
}

.empty-state {
  padding: 40px 0;
}
</style>