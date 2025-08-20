<template>
  <div v-if="visible" class="loading-spinner" :class="{ 'fullscreen': fullscreen }">
    <div class="spinner-content">
      <el-icon class="loading-icon" :size="size">
        <Loading />
      </el-icon>
      <p v-if="text" class="loading-text">{{ text }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Loading } from '@element-plus/icons-vue'

interface Props {
  visible: boolean
  text?: string
  fullscreen?: boolean
  size?: number
}

withDefaults(defineProps<Props>(), {
  text: '',
  fullscreen: false,
  size: 32
})
</script>

<style scoped>
.loading-spinner {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.8);
  z-index: 1000;
}

.loading-spinner.fullscreen {
  position: fixed;
  background: rgba(0, 0, 0, 0.5);
}

.spinner-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.loading-icon {
  animation: rotate 1s linear infinite;
  color: var(--el-color-primary);
}

.loading-text {
  margin: 0;
  color: var(--el-text-color-primary);
  font-size: 14px;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>