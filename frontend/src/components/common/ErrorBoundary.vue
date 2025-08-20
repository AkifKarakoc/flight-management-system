<template>
  <div class="error-boundary">
    <div v-if="hasError" class="error-display">
      <el-result
          icon="error"
          title="Something went wrong"
          :sub-title="errorMessage"
      >
        <template #extra>
          <div class="error-actions">
            <el-button type="primary" @click="retry">
              <el-icon><Refresh /></el-icon>
              Try Again
            </el-button>
            <el-button @click="goHome">
              <el-icon><House /></el-icon>
              Go to Dashboard
            </el-button>
          </div>
        </template>
      </el-result>

      <!-- Error Details (for development) -->
      <div v-if="showDetails" class="error-details">
        <el-card shadow="hover">
          <template #header>
            <div class="error-header">
              <h4>Error Details</h4>
              <el-button @click="showDetails = false" size="small" text>
                Hide Details
              </el-button>
            </div>
          </template>
          <pre class="error-stack">{{ errorStack }}</pre>
        </el-card>
      </div>

      <div v-else class="show-details">
        <el-button @click="showDetails = true" size="small" text>
          Show Error Details
        </el-button>
      </div>
    </div>

    <slot v-else />
  </div>
</template>

<script setup lang="ts">
import { ref, onErrorCaptured } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh, House } from '@element-plus/icons-vue'

interface Emits {
  (e: 'error', error: Error): void
  (e: 'retry'): void
}

const emit = defineEmits<Emits>()
const router = useRouter()

const hasError = ref(false)
const errorMessage = ref('')
const errorStack = ref('')
const showDetails = ref(false)

onErrorCaptured((error: Error) => {
  console.error('Error caught by boundary:', error)

  hasError.value = true
  errorMessage.value = error.message || 'An unexpected error occurred'
  errorStack.value = error.stack || 'No stack trace available'

  emit('error', error)

  // Prevent error from propagating
  return false
})

const retry = () => {
  hasError.value = false
  errorMessage.value = ''
  errorStack.value = ''
  showDetails.value = false
  emit('retry')
}

const goHome = () => {
  router.push('/')
}

// Method to manually trigger error state
const triggerError = (error: Error) => {
  hasError.value = true
  errorMessage.value = error.message
  errorStack.value = error.stack || ''
}

defineExpose({ triggerError })
</script>

<style scoped>
.error-boundary {
  width: 100%;
  height: 100%;
}

.error-display {
  padding: 40px 20px;
  text-align: center;
}

.error-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
}

.error-details {
  margin-top: 30px;
  max-width: 800px;
  margin-left: auto;
  margin-right: auto;
}

.error-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.error-header h4 {
  margin: 0;
  color: var(--el-text-color-primary);
}

.error-stack {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  line-height: 1.4;
  color: var(--el-text-color-regular);
  background: var(--el-bg-color-page);
  padding: 16px;
  border-radius: 4px;
  overflow-x: auto;
  white-space: pre-wrap;
  word-break: break-word;
  max-height: 300px;
  overflow-y: auto;
}

.show-details {
  margin-top: 20px;
}

@media (max-width: 768px) {
  .error-display {
    padding: 20px 16px;
  }

  .error-actions {
    flex-direction: column;
    align-items: center;
  }
}
</style>