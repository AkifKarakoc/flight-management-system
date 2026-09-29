<template>
  <div class="dashboard">
    <!-- Hero Section with Modern Design -->
    <div class="hero-section">
      <div class="hero-background">
        <div class="floating-shapes">
          <div class="shape shape-1"></div>
          <div class="shape shape-2"></div>
          <div class="shape shape-3"></div>
          <div class="shape shape-4"></div>
        </div>
      </div>

      <div class="hero-content">
        <div class="hero-main">
          <div class="welcome-section">
            <div class="time-greeting">{{ timeGreeting }} 👋</div>
            <h1 class="hero-title">Flight Operations Dashboard</h1>
            <p class="hero-subtitle">Monitor and manage your flight operations in real-time</p>
          </div>

          <div class="hero-actions">
            <div v-if="dashboardStore.lastUpdated" class="last-updated">
              <el-icon size="14"><Clock /></el-icon>
              <span>Last updated {{ dashboardStore.lastUpdated }}</span>
            </div>
            <el-button
              @click="refreshData"
              :loading="dashboardStore.loading"
              class="hero-refresh-btn"
              circle
            >
              <el-icon><Refresh /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="hero-stats">
          <div class="quick-stat">
            <div class="stat-icon">
              <el-icon size="20"><Tickets /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ dashboardStore.stats.total || 0 }}</div>
              <div class="stat-label">Flights Today</div>
            </div>
          </div>

          <div class="quick-stat">
            <div class="stat-icon info">
              <el-icon size="20"><Promotion /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ dashboardStore.stats.inFlight || 0 }}</div>
              <div class="stat-label">In-Flight</div>
            </div>
          </div>

          <div class="quick-stat">
            <div class="stat-icon success">
              <el-icon size="20"><Check /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ dashboardStore.stats.arrived || 0 }}</div>
              <div class="stat-label">Arrived</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Enhanced Stats Grid -->
    <div class="stats-section">
      <div class="section-header">
        <h2>Flight Operations Overview</h2>
        <p>Real-time insights into your flight operations</p>
      </div>

      <div class="stats-grid">
        <StatsCard
          :icon="Tickets"
          label="Total Flights Today"
          :value="dashboardStore.stats.total || 0"
          card-type="primary"
        />

        <StatsCard
          :icon="Clock"
          label="Scheduled"
          :value="dashboardStore.stats.scheduled || 0"
          card-type="info"
        />

        <StatsCard
          :icon="Warning"
          label="Delayed"
          :value="dashboardStore.stats.delayed || 0"
          card-type="warning"
        />

        <StatsCard
          :icon="Promotion"
          label="In-Flight"
          :value="dashboardStore.stats.inFlight || 0"
          card-type="success"
        />

        <StatsCard
          :icon="Check"
          label="Arrived"
          :value="dashboardStore.stats.arrived || 0"
          card-type="primary"
        />

        <StatsCard
          :icon="Van"
          label="Fleet — Aircraft"
          :value="dashboardStore.network.aircraft || 0"
          card-type="info"
        />
      </div>
    </div>

    <!-- Content Grid -->
    <div class="content-section">
      <div class="content-grid">
        <!-- Recent Flights Card -->
        <div class="main-card recent-flights-card">
          <div class="card-header">
            <div class="header-title">
              <div class="title-icon">
                <el-icon size="18"><Clock /></el-icon>
              </div>
              <div class="title-content">
                <h3>Recent Flight Activity</h3>
                <p>Latest flight updates and status changes</p>
              </div>
            </div>
            <el-button
              text
              type="primary"
              @click="$router.push('/flights')"
              class="view-all-btn"
            >
              View All <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
          <div class="card-content">
            <RecentFlights
              :flights="dashboardStore.recentFlights"
              :loading="dashboardStore.loading"
            />
          </div>
        </div>

        <!-- Network Overview & System Status -->
        <div class="sidebar-cards">
          <!-- Network Overview Card -->
          <div class="side-card network-card">
            <div class="card-header">
              <div class="header-title">
                <div class="title-icon">
                  <el-icon size="18"><Connection /></el-icon>
                </div>
                <div class="title-content">
                  <h3>Network Overview</h3>
                  <p>Reference data at a glance</p>
                </div>
              </div>
            </div>
            <div class="card-content">
              <div class="network-grid">
                <div
                  v-for="tile in networkTiles"
                  :key="tile.key"
                  class="network-tile"
                  :class="tile.type"
                >
                  <div class="tile-icon">
                    <el-icon size="18"><component :is="tile.icon" /></el-icon>
                  </div>
                  <div class="tile-info">
                    <div class="tile-value">{{ tile.value || 0 }}</div>
                    <div class="tile-label">{{ tile.label }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- System Status Card -->
          <div class="side-card system-status-card">
            <div class="card-header">
              <div class="header-title">
                <div class="title-icon">
                  <el-icon size="18"><Monitor /></el-icon>
                </div>
                <div class="title-content">
                  <h3>System Status</h3>
                  <p>Live service connectivity</p>
                </div>
              </div>
            </div>
            <div class="card-content">
              <div class="status-items">
                <div class="status-item" v-for="item in systemStatusItems" :key="item.label">
                  <div class="status-indicator" :class="item.status"></div>
                  <div class="status-info">
                    <div class="status-name">{{ item.label }}</div>
                    <div class="status-value" :class="item.status">
                      {{ statusLabel(item.status) }}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import {
  Refresh, Tickets, Promotion, Clock, Warning, Check, Van,
  TrophyBase, Location, Guide, Connection, Monitor, ArrowRight
} from '@element-plus/icons-vue'
import { useDashboardStore } from '@/stores/dashboard'
import StatsCard from '@/components/dashboard/StatsCard.vue'
import RecentFlights from '@/components/dashboard/RecentFlights.vue'

const dashboardStore = useDashboardStore()

const timeGreeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return 'Good Morning'
  if (hour < 17) return 'Good Afternoon'
  return 'Good Evening'
})

const networkTiles = computed(() => [
  {
    key: 'airlines',
    label: 'Airlines',
    value: dashboardStore.network.airlines,
    icon: TrophyBase,
    type: 'primary'
  },
  {
    key: 'airports',
    label: 'Airports',
    value: dashboardStore.network.airports,
    icon: Location,
    type: 'info'
  },
  {
    key: 'aircraft',
    label: 'Aircraft',
    value: dashboardStore.network.aircraft,
    icon: Van,
    type: 'success'
  },
  {
    key: 'routes',
    label: 'Routes',
    value: dashboardStore.network.routes,
    icon: Guide,
    type: 'warning'
  }
])

const systemStatusItems = computed(() => [
  { label: 'Flight Service', status: dashboardStore.systemStatus.flightService },
  { label: 'Reference Service', status: dashboardStore.systemStatus.referenceService },
  { label: 'Database', status: dashboardStore.systemStatus.database }
])

const statusLabel = (status: string) => {
  switch (status) {
    case 'online':
      return 'Online'
    case 'offline':
      return 'Offline'
    default:
      return 'Checking'
  }
}

const refreshData = () => {
  dashboardStore.loadDashboardData()
}

onMounted(() => {
  dashboardStore.loadDashboardData()
})
</script>

<style scoped>
.dashboard {
  min-height: 100vh;
  animation: fadeIn 0.8s ease-out;
}

/* Hero Section */
.hero-section {
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: var(--radius-2xl);
  margin-bottom: var(--spacing-2xl);
  overflow: hidden;
  min-height: 280px;
}

.hero-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
}

.floating-shapes {
  position: absolute;
  width: 100%;
  height: 100%;
}

.shape {
  position: absolute;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  animation: float 8s ease-in-out infinite;
}

.shape-1 {
  width: 120px;
  height: 120px;
  top: 20%;
  left: 10%;
  animation-delay: 0s;
}

.shape-2 {
  width: 80px;
  height: 80px;
  top: 60%;
  left: 70%;
  animation-delay: 2s;
}

.shape-3 {
  width: 60px;
  height: 60px;
  top: 30%;
  left: 80%;
  animation-delay: 4s;
}

.shape-4 {
  width: 100px;
  height: 100px;
  top: 80%;
  left: 20%;
  animation-delay: 6s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
    opacity: 0.3;
  }
  50% {
    transform: translateY(-20px) rotate(180deg);
    opacity: 0.6;
  }
}

.hero-content {
  position: relative;
  z-index: 10;
  padding: var(--spacing-2xl);
  color: white;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.hero-main {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.welcome-section {
  flex: 1;
}

.time-greeting {
  font-size: 16px;
  font-weight: 500;
  opacity: 0.9;
  margin-bottom: var(--spacing-sm);
}

.hero-title {
  font-size: 36px;
  font-weight: 800;
  margin: 0 0 var(--spacing-sm) 0;
  line-height: 1.2;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.hero-subtitle {
  font-size: 18px;
  opacity: 0.9;
  margin: 0;
  font-weight: 400;
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.last-updated {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  font-size: 13px;
  font-weight: 500;
  opacity: 0.9;
  white-space: nowrap;
}

.hero-refresh-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  transition: all var(--transition-normal);
  backdrop-filter: blur(10px);
  width: 48px;
  height: 48px;
}

.hero-refresh-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(1.1) rotate(180deg);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
}

.hero-stats {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-xl);
}

.quick-stat {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  padding: var(--spacing-lg);
  border-radius: var(--radius-lg);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.quick-stat .stat-icon {
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.quick-stat .stat-icon.info {
  background: rgba(6, 182, 212, 0.3);
}

.quick-stat .stat-icon.success {
  background: rgba(16, 185, 129, 0.3);
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-number {
  font-size: 24px;
  font-weight: 700;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  opacity: 0.8;
  font-weight: 500;
}

/* Stats Section */
.stats-section {
  margin-bottom: var(--spacing-2xl);
}

.section-header {
  text-align: center;
  margin-bottom: var(--spacing-xl);
}

.section-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 var(--spacing-sm) 0;
}

.section-header p {
  font-size: 16px;
  color: var(--text-secondary);
  margin: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: var(--spacing-xl);
}

/* Content Section */
.content-section {
  margin-bottom: var(--spacing-2xl);
}

.content-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: var(--spacing-xl);
}

.main-card,
.side-card {
  background: white;
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-md);
  overflow: hidden;
  transition: all var(--transition-normal);
}

.main-card:hover,
.side-card:hover {
  box-shadow: var(--shadow-lg);
  transform: translateY(-2px);
}

.card-header {
  padding: var(--spacing-xl) var(--spacing-xl) var(--spacing-lg);
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #f3f4f6;
}

.header-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.title-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #667eea;
}

.title-content h3 {
  margin: 0 0 var(--spacing-xs) 0;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.title-content p {
  margin: 0;
  font-size: 13px;
  color: var(--text-secondary);
}

.view-all-btn {
  font-weight: 600;
  color: #667eea;
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: all var(--transition-normal);
}

.view-all-btn:hover {
  transform: translateX(4px);
}

.card-content {
  padding: var(--spacing-xl);
}

/* Sidebar Cards */
.sidebar-cards {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xl);
}

/* Network Overview */
.network-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-md);
}

.network-tile {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-lg);
  border-radius: var(--radius-lg);
  transition: all var(--transition-normal);
  border: 1px solid transparent;
}

.network-tile:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.network-tile.primary {
  background: rgba(102, 126, 234, 0.1);
  border-color: rgba(102, 126, 234, 0.2);
  color: #667eea;
}

.network-tile.info {
  background: rgba(6, 182, 212, 0.1);
  border-color: rgba(6, 182, 212, 0.2);
  color: #0891b2;
}

.network-tile.success {
  background: rgba(16, 185, 129, 0.1);
  border-color: rgba(16, 185, 129, 0.2);
  color: #059669;
}

.network-tile.warning {
  background: rgba(245, 158, 11, 0.1);
  border-color: rgba(245, 158, 11, 0.2);
  color: #d97706;
}

.tile-icon {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  background: currentColor;
  color: white;
  flex-shrink: 0;
}

.tile-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.tile-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.1;
}

.tile-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
}

/* System Status */
.status-items {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.status-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md);
  background: #f8fafc;
  border-radius: var(--radius-md);
  border: 1px solid #e5e7eb;
}

.status-indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  flex-shrink: 0;
  animation: pulse 2s infinite;
}

.status-indicator.online {
  background: #10b981;
  box-shadow: 0 0 0 4px rgba(16, 185, 129, 0.2);
}

.status-indicator.offline {
  background: #ef4444;
  box-shadow: 0 0 0 4px rgba(239, 68, 68, 0.2);
}

.status-indicator.checking {
  background: #9ca3af;
  box-shadow: 0 0 0 4px rgba(156, 163, 175, 0.2);
}

.status-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-primary);
}

.status-value {
  font-size: 12px;
  font-weight: 600;
}

.status-value.online {
  color: #10b981;
}

.status-value.offline {
  color: #ef4444;
}

.status-value.checking {
  color: #9ca3af;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Responsive Design */
@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .hero-content {
    padding: var(--spacing-lg);
  }

  .hero-main {
    flex-direction: column;
    gap: var(--spacing-lg);
    margin-bottom: var(--spacing-lg);
  }

  .hero-title {
    font-size: 28px;
  }

  .hero-subtitle {
    font-size: 16px;
  }

  .hero-stats {
    flex-direction: column;
    gap: var(--spacing-md);
  }

  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
    gap: var(--spacing-md);
  }

  .content-grid {
    gap: var(--spacing-lg);
  }

  .network-grid {
    grid-template-columns: 1fr;
  }

  .card-header,
  .card-content {
    padding-left: var(--spacing-lg);
    padding-right: var(--spacing-lg);
  }
}

@media (max-width: 480px) {
  .hero-content {
    padding: var(--spacing-md);
  }

  .hero-title {
    font-size: 24px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .section-header h2 {
    font-size: 24px;
  }
}
</style>
