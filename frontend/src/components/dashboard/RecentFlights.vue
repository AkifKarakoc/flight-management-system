<template>
  <div class="modern-recent-flights">
    <div v-loading="loading" class="flights-container">
      <div v-if="flights.length === 0 && !loading" class="empty-state">
        <div class="empty-icon">
          <el-icon size="48"><Promotion /></el-icon>
        </div>
        <h3>No Recent Flights</h3>
        <p>Flight data will appear here once you have scheduled flights</p>
        <el-button type="primary" @click="$router.push('/flights/create')">
          Schedule Your First Flight
        </el-button>
      </div>

      <div v-else class="flights-list">
        <div 
          v-for="flight in displayFlights" 
          :key="flight.id"
          class="flight-card"
          @click="$router.push(`/flights/${flight.id}`)"
        >
          <div class="flight-header">
            <div class="flight-info">
              <div class="flight-number">{{ flight.flightNumber }}</div>
              <div class="airline-info">
                <div class="airline-code">{{ flight.airline?.iata || 'N/A' }}</div>
                <div class="airline-name">{{ flight.airline?.name || 'Unknown Airline' }}</div>
              </div>
            </div>
            <div class="flight-status">
              <div class="status-badge" :class="getStatusClass(flight.status)">
                <el-icon size="12">
                  <component :is="getStatusIcon(flight.status)" />
                </el-icon>
                {{ flight.status }}
              </div>
            </div>
          </div>

          <div class="flight-route">
            <div class="airport-info origin">
              <div class="airport-code">{{ flight.route?.originAirport?.iata || 'N/A' }}</div>
              <div class="airport-city">{{ flight.route?.originAirport?.city || 'Unknown' }}</div>
            </div>

            <div class="route-connector">
              <div class="route-line"></div>
              <div class="route-icon">
                <el-icon size="16"><Right /></el-icon>
              </div>
              <div class="route-line"></div>
            </div>

            <div class="airport-info destination">
              <div class="airport-code">{{ flight.route?.destinationAirport?.iata || 'N/A' }}</div>
              <div class="airport-city">{{ flight.route?.destinationAirport?.city || 'Unknown' }}</div>
            </div>
          </div>

          <div class="flight-details">
            <div class="detail-item">
              <el-icon size="14"><Clock /></el-icon>
              <span class="detail-label">Departure:</span>
              <span class="detail-value">{{ formatTime(flight.scheduledDeparture) }}</span>
            </div>
            <div class="detail-item">
              <el-icon size="14"><Calendar /></el-icon>
              <span class="detail-label">Date:</span>
              <span class="detail-value">{{ formatDate(flight.flightDate) }}</span>
            </div>
            <div class="detail-item" v-if="flight.aircraft">
              <el-icon size="14"><Van /></el-icon>
              <span class="detail-label">Aircraft:</span>
              <span class="detail-value">{{ flight.aircraft.registrationNumber }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Right, Promotion, Clock, Calendar, Van,
  Check, Warning, Timer, CircleCheck
} from '@element-plus/icons-vue'
import { formatTime, formatDate } from '@/utils/date'
import type { Flight } from '@/types/api'

interface Props {
  flights: Flight[]
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  loading: false
})

const router = useRouter()

const displayFlights = computed(() => {
  return props.flights.slice(0, 5) // Show max 5 flights
})

const getStatusClass = (status: string) => {
  switch (status) {
    case 'SCHEDULED': return 'status-scheduled'
    case 'DEPARTED': return 'status-departed'
    case 'ARRIVED': return 'status-arrived'
    case 'DELAYED': return 'status-delayed'
    case 'CANCELLED': return 'status-cancelled'
    default: return 'status-default'
  }
}

const getStatusIcon = (status: string) => {
  switch (status) {
    case 'SCHEDULED': return Timer
    case 'DEPARTED': return CircleCheck
    case 'ARRIVED': return Check
    case 'DELAYED': return Warning
    case 'CANCELLED': return Warning
    default: return Clock
  }
}
</script>

<style scoped>
.modern-recent-flights {
  height: 100%;
}

.flights-container {
  height: 100%;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-2xl);
  text-align: center;
  color: var(--text-secondary);
}

.empty-icon {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #667eea;
  margin-bottom: var(--spacing-lg);
}

.empty-state h3 {
  margin: 0 0 var(--spacing-sm) 0;
  color: var(--text-primary);
  font-size: 18px;
}

.empty-state p {
  margin: 0 0 var(--spacing-lg) 0;
  font-size: 14px;
}

.flights-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
  max-height: 400px;
  overflow-y: auto;
  padding-right: var(--spacing-sm);
}

.flight-card {
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  cursor: pointer;
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
}

.flight-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--primary-gradient);
  opacity: 0;
  transition: opacity var(--transition-normal);
}

.flight-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
  border-color: #667eea;
}

.flight-card:hover::before {
  opacity: 1;
}

.flight-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-md);
}

.flight-info {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.flight-number {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.airline-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.airline-code {
  background: #f3f4f6;
  color: var(--text-primary);
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-size: 11px;
  font-weight: 600;
}

.airline-name {
  font-size: 12px;
  color: var(--text-secondary);
}

.flight-status {
  display: flex;
  align-items: flex-start;
}

.status-badge {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.status-scheduled {
  background: rgba(107, 114, 128, 0.1);
  color: #6b7280;
}

.status-departed {
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.status-arrived {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.status-delayed {
  background: rgba(251, 191, 36, 0.1);
  color: #f59e0b;
}

.status-cancelled {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.flight-route {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--spacing-md);
  padding: var(--spacing-md) 0;
  border-top: 1px solid #f3f4f6;
  border-bottom: 1px solid #f3f4f6;
}

.airport-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  flex: 1;
}

.airport-code {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 2px;
}

.airport-city {
  font-size: 11px;
  color: var(--text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.route-connector {
  display: flex;
  align-items: center;
  flex: 1;
  margin: 0 var(--spacing-md);
}

.route-line {
  flex: 1;
  height: 2px;
  background: linear-gradient(90deg, transparent, #667eea, transparent);
}

.route-icon {
  padding: 0 var(--spacing-sm);
  color: #667eea;
}

.flight-details {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-md);
}

.detail-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  font-size: 12px;
  color: var(--text-secondary);
}

.detail-label {
  font-weight: 500;
}

.detail-value {
  color: var(--text-primary);
  font-weight: 600;
}

/* Custom scrollbar */
.flights-list::-webkit-scrollbar {
  width: 4px;
}

.flights-list::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 2px;
}

.flights-list::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 2px;
}

.flights-list::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}

@media (max-width: 768px) {
  .flight-card {
    padding: var(--spacing-md);
  }
  
  .flight-header {
    flex-direction: column;
    gap: var(--spacing-sm);
    align-items: flex-start;
  }
  
  .flight-route {
    flex-direction: column;
    gap: var(--spacing-sm);
  }
  
  .route-connector {
    transform: rotate(90deg);
    margin: var(--spacing-sm) 0;
    width: 60px;
    align-self: center;
  }
  
  .flight-details {
    flex-direction: column;
    gap: var(--spacing-sm);
  }
}
</style>