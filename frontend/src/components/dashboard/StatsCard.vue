<template>
  <div class="modern-stats-card" :class="cardType">
    <div class="card-background"></div>
    <div class="stats-content">
      <div class="stats-icon">
        <el-icon :size="28">
          <component :is="icon" />
        </el-icon>
      </div>
      <div class="stats-info">
        <div class="stats-value">{{ formattedValue }}</div>
        <div class="stats-label">{{ label }}</div>
        <div class="stats-trend" v-if="trend">
          <el-icon size="14">
            <TrendCharts />
          </el-icon>
          <span :class="trendClass">{{ trend }}</span>
        </div>
      </div>
      <div class="stats-decoration">
        <div class="decoration-circle"></div>
        <div class="decoration-circle"></div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { Component } from 'vue'
import { TrendCharts } from '@element-plus/icons-vue'

interface Props {
  icon: Component
  label: string
  value: number | string
  trend?: string
  cardType?: 'primary' | 'success' | 'warning' | 'danger' | 'info'
}

const props = withDefaults(defineProps<Props>(), {
  cardType: 'primary'
})

const formattedValue = computed(() => {
  if (typeof props.value === 'number') {
    return props.value.toLocaleString()
  }
  return props.value
})

const trendClass = computed(() => {
  if (!props.trend) return ''
  
  if (props.trend.startsWith('+')) {
    return 'trend-positive'
  } else if (props.trend.startsWith('-')) {
    return 'trend-negative'
  }
  return 'trend-neutral'
})
</script>

<style scoped>
.modern-stats-card {
  position: relative;
  background: white;
  border-radius: var(--radius-xl);
  padding: var(--spacing-xl);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-light);
  cursor: pointer;
  transition: all var(--transition-normal);
  overflow: hidden;
}

.modern-stats-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-xl);
}

.card-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--card-gradient);
}

.modern-stats-card.primary {
  --card-gradient: var(--primary-gradient);
  --icon-bg: var(--primary-gradient);
}

.modern-stats-card.success {
  --card-gradient: var(--success-gradient);
  --icon-bg: var(--success-gradient);
}

.modern-stats-card.warning {
  --card-gradient: var(--warning-gradient);
  --icon-bg: var(--warning-gradient);
}

.modern-stats-card.danger {
  --card-gradient: var(--danger-gradient);
  --icon-bg: var(--danger-gradient);
}

.modern-stats-card.info {
  --card-gradient: var(--info-gradient);
  --icon-bg: var(--info-gradient);
}

.stats-content {
  position: relative;
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  z-index: 2;
}

.stats-icon {
  width: 64px;
  height: 64px;
  background: var(--icon-bg);
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: var(--shadow-md);
  flex-shrink: 0;
}

.stats-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.stats-value {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1;
  letter-spacing: -0.5px;
}

.stats-label {
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 500;
  margin: 0;
}

.stats-trend {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  font-size: 12px;
  font-weight: 600;
  margin-top: var(--spacing-xs);
}

.trend-positive {
  color: #10b981;
}

.trend-negative {
  color: #ef4444;
}

.trend-neutral {
  color: var(--text-secondary);
}

.stats-decoration {
  position: absolute;
  top: -20px;
  right: -20px;
  opacity: 0.1;
}

.decoration-circle {
  width: 80px;
  height: 80px;
  background: var(--icon-bg);
  border-radius: 50%;
  position: absolute;
}

.decoration-circle:first-child {
  top: 0;
  right: 0;
}

.decoration-circle:last-child {
  top: 20px;
  right: 20px;
  width: 40px;
  height: 40px;
}

@media (max-width: 768px) {
  .modern-stats-card {
    padding: var(--spacing-lg);
  }
  
  .stats-content {
    gap: var(--spacing-md);
  }
  
  .stats-icon {
    width: 48px;
    height: 48px;
  }
  
  .stats-value {
    font-size: 24px;
  }
}
</style>