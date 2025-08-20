<template>
  <div class="import-results">
    <el-card shadow="hover">
      <template #header>
        <div class="results-header">
          <h3>Import Results</h3>
          <el-button @click="$emit('close')" size="small" circle>
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
      </template>

      <!-- Summary Stats -->
      <div class="results-summary">
        <div class="summary-grid">
          <div class="summary-item total">
            <div class="summary-icon">
              <el-icon :size="24"><Document /></el-icon>
            </div>
            <div class="summary-content">
              <span class="summary-value">{{ results.totalCount }}</span>
              <span class="summary-label">Total Records</span>
            </div>
          </div>

          <div class="summary-item success">
            <div class="summary-icon">
              <el-icon :size="24"><SuccessFilled /></el-icon>
            </div>
            <div class="summary-content">
              <span class="summary-value">{{ results.successCount }}</span>
              <span class="summary-label">Successful</span>
            </div>
          </div>

          <div class="summary-item error">
            <div class="summary-icon">
              <el-icon :size="24"><Warning /></el-icon>
            </div>
            <div class="summary-content">
              <span class="summary-value">{{ results.failureCount }}</span>
              <span class="summary-label">Failed</span>
            </div>
          </div>

          <div class="summary-item percentage">
            <div class="summary-icon">
              <el-icon :size="24"><TrendCharts /></el-icon>
            </div>
            <div class="summary-content">
              <span class="summary-value">{{ successPercentage }}%</span>
              <span class="summary-label">Success Rate</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Status Alert -->
      <el-alert
          :title="alertTitle"
          :type="alertType"
          :description="results.message"
          show-icon
          :closable="false"
          class="results-alert"
      />

      <!-- Error Details -->
      <div v-if="results.errors && results.errors.length > 0" class="error-details">
        <el-divider content-position="left">
          <span class="error-title">Error Details ({{ results.errors.length }})</span>
        </el-divider>

        <div class="error-list">
          <el-scrollbar height="200px">
            <div
                v-for="(error, index) in results.errors"
                :key="index"
                class="error-item"
            >
              <el-tag type="danger" size="small">{{ index + 1 }}</el-tag>
              <span class="error-message">{{ error }}</span>
            </div>
          </el-scrollbar>
        </div>
      </div>

      <!-- Actions -->
      <div class="results-actions">
        <el-button @click="$emit('close')">
          Close
        </el-button>
        <el-button
            v-if="results.successCount > 0"
            type="primary"
            @click="$emit('refresh')"
        >
          <el-icon><Refresh /></el-icon>
          Refresh Flight List
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import {
  Close,
  Document,
  SuccessFilled,
  Warning,
  TrendCharts,
  Refresh
} from '@element-plus/icons-vue'
import type { ImportResponse } from '@/api/excel'

interface Props {
  results: ImportResponse
}

interface Emits {
  (e: 'close'): void
  (e: 'refresh'): void
}

const props = defineProps<Props>()
defineEmits<Emits>()

const successPercentage = computed(() => {
  if (props.results.totalCount === 0) return 0
  return Math.round((props.results.successCount / props.results.totalCount) * 100)
})

const alertType = computed(() => {
  if (props.results.failureCount === 0) return 'success'
  if (props.results.successCount === 0) return 'error'
  return 'warning'
})

const alertTitle = computed(() => {
  if (props.results.failureCount === 0) return 'Import Completed Successfully'
  if (props.results.successCount === 0) return 'Import Failed'
  return 'Import Completed with Warnings'
})
</script>

<style scoped>
.import-results {
  margin-top: 20px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.results-header h3 {
  margin: 0;
  color: var(--el-text-color-primary);
}

.results-summary {
  margin-bottom: 20px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
}

.summary-item.total {
  background: var(--el-color-info-light-9);
  border-color: var(--el-color-info-light-7);
}

.summary-item.success {
  background: var(--el-color-success-light-9);
  border-color: var(--el-color-success-light-7);
}

.summary-item.error {
  background: var(--el-color-danger-light-9);
  border-color: var(--el-color-danger-light-7);
}

.summary-item.percentage {
  background: var(--el-color-primary-light-9);
  border-color: var(--el-color-primary-light-7);
}

.summary-icon {
  flex-shrink: 0;
}

.summary-content {
  display: flex;
  flex-direction: column;
}

.summary-value {
  font-size: 24px;
  font-weight: bold;
  line-height: 1;
  color: var(--el-text-color-primary);
}

.summary-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}

.results-alert {
  margin-bottom: 20px;
}

.error-details {
  margin: 20px 0;
}

.error-title {
  font-weight: 500;
  color: var(--el-color-danger);
}

.error-list {
  background: var(--el-bg-color-page);
  border-radius: 6px;
  padding: 12px;
}

.error-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 8px;
  padding: 8px;
  background: white;
  border-radius: 4px;
  border-left: 3px solid var(--el-color-danger);
}

.error-item:last-child {
  margin-bottom: 0;
}

.error-message {
  flex: 1;
  font-size: 13px;
  line-height: 1.4;
  color: var(--el-text-color-regular);
}

.results-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--el-border-color-lighter);
}

@media (max-width: 768px) {
  .summary-grid {
    grid-template-columns: 1fr;
  }

  .results-actions {
    flex-direction: column;
  }
}
</style>