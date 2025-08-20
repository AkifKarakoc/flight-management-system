<template>
  <div class="flight-route">
    <div class="route-path">
      <span class="airport origin">{{ route.originAirport.iata }}</span>

      <div class="route-line">
        <el-icon class="route-arrow"><Right /></el-icon>
        <span v-if="route.isDirectRoute === false" class="via-info">
          +{{ (route.segmentCount || 1) - 1 }}
        </span>
      </div>

      <span class="airport destination">{{ route.destinationAirport.iata }}</span>
    </div>

    <div v-if="showDetails" class="route-details">
      <div class="airport-details">
        <div class="origin-details">
          <span class="city">{{ route.originAirport.city }}</span>
          <span class="airport-name">{{ route.originAirport.name }}</span>
        </div>

        <div v-if="route.viaAirports.length > 0" class="via-details">
          <span class="via-label">Via:</span>
          <span v-for="(via, index) in route.viaAirports" :key="via.id" class="via-airport">
            {{ via.iata }}{{ index < route.viaAirports.length - 1 ? ', ' : '' }}
          </span>
        </div>

        <div class="destination-details">
          <span class="city">{{ route.destinationAirport.city }}</span>
          <span class="airport-name">{{ route.destinationAirport.name }}</span>
        </div>
      </div>

      <div class="route-meta">
        <el-tag :type="route.isDirectRoute !== false ? 'success' : 'info'" size="small">
          {{ route.isDirectRoute !== false ? 'Direct' : 'Connecting' }}
        </el-tag>
        <span class="duration">{{ formatDuration(route.estimatedDuration) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Right } from '@element-plus/icons-vue'
import type { Route } from '@/types/api'

interface Props {
  route: Route
  showDetails?: boolean
}

withDefaults(defineProps<Props>(), {
  showDetails: false
})

const formatDuration = (minutes: number): string => {
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return hours > 0 ? `${hours}h ${mins}m` : `${mins}m`
}
</script>

<style scoped>
.flight-route {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.route-path {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.airport {
  font-size: 16px;
  color: var(--el-text-color-primary);
  padding: 4px 8px;
  background: var(--el-bg-color-page);
  border-radius: 4px;
}

.origin {
  color: var(--el-color-primary);
}

.destination {
  color: var(--el-color-success);
}

.route-line {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  justify-content: center;
}

.route-arrow {
  color: var(--el-text-color-secondary);
}

.via-info {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  background: var(--el-color-info-light-9);
  padding: 2px 6px;
  border-radius: 10px;
}

.route-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 8px;
  background: var(--el-bg-color-page);
  border-radius: 6px;
  border: 1px solid var(--el-border-color-lighter);
}

.airport-details {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  gap: 16px;
  align-items: center;
}

.origin-details,
.destination-details {
  display: flex;
  flex-direction: column;
}

.origin-details {
  text-align: left;
}

.destination-details {
  text-align: right;
}

.city {
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.airport-name {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.via-details {
  text-align: center;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.via-label {
  font-weight: 500;
  margin-right: 4px;
}

.via-airport {
  color: var(--el-text-color-primary);
}

.route-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.duration {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>