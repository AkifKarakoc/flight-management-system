<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h1>Dashboard</h1>
      <el-button @click="refreshData" :loading="dashboardStore.loading">
        <el-icon><Refresh /></el-icon>
        Refresh
      </el-button>
    </div>

    <!-- Stats Cards -->
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="12" :sm="6">
        <StatsCard
            :icon="Promotion"
            label="Total Flights Today"
            :value="dashboardStore.stats.total"
            icon-color="#409eff"
        />
      </el-col>

      <el-col :xs="12" :sm="6">
        <StatsCard
            :icon="Clock"
            label="Scheduled"
            :value="dashboardStore.stats.scheduled"
            icon-color="#67c23a"
        />
      </el-col>

      <el-col :xs="12" :sm="6">
        <StatsCard
            :icon="Warning"
            label="Delayed"
            :value="dashboardStore.stats.delayed"
            icon-color="#e6a23c"
        />
      </el-col>

      <el-col :xs="12" :sm="6">
        <StatsCard
            :icon="Check"
            label="Completed"
            :value="dashboardStore.stats.arrived"
            icon-color="#67c23a"
        />
      </el-col>
    </el-row>

    <!-- Recent Flights -->
    <div class="content-section">
      <RecentFlights
          :flights="dashboardStore.recentFlights"
          :loading="dashboardStore.loading"
      />
    </div>

    <!-- Quick Actions -->
    <el-row :gutter="16" class="quick-actions">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="action-card" @click="$router.push('/flights/create')">
          <div class="action-content">
            <el-icon size="24"><Plus /></el-icon>
            <span>Create Flight</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="action-card" @click="$router.push('/routes')">
          <div class="action-content">
            <el-icon size="24"><Guide /></el-icon>
            <span>Manage Routes</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="action-card" @click="$router.push('/airports')">
          <div class="action-content">
            <el-icon size="24"><Location /></el-icon>
            <span>Airports</span>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="action-card" @click="$router.push('/airlines')">
          <div class="action-content">
            <el-icon size="24"><TrophyBase /></el-icon>
            <span>Airlines</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import {
  Refresh, Promotion, Clock, Warning, Check,
  Plus, Guide, Location, TrophyBase
} from '@element-plus/icons-vue'
import { useDashboardStore } from '@/stores/dashboard'
import StatsCard from '@/components/dashboard/StatsCard.vue'
import RecentFlights from '@/components/dashboard/RecentFlights.vue'

const dashboardStore = useDashboardStore()

const refreshData = () => {
  dashboardStore.loadDashboardData()
}

onMounted(() => {
  dashboardStore.loadDashboardData()
})
</script>

<style scoped>
.dashboard {
  max-width: 1200px;
  margin: 0 auto;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.dashboard-header h1 {
  margin: 0;
  color: var(--el-text-color-primary);
}

.stats-row {
  margin-bottom: 24px;
}

.content-section {
  margin-bottom: 24px;
}

.quick-actions {
  margin-bottom: 24px;
}

.action-card {
  cursor: pointer;
  transition: transform 0.2s;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-card:hover {
  transform: translateY(-2px);
}

.action-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: var(--el-text-color-primary);
}

@media (max-width: 768px) {
  .dashboard-header {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .quick-actions .el-col {
    margin-bottom: 16px;
  }
}
</style>