<template>
  <div v-if="visible" class="modern-loading-spinner" :class="{ 'fullscreen': fullscreen }">
    <div class="spinner-container">
      <div class="spinner-backdrop"></div>
      <div class="spinner-content">
        <!-- Modern animated loading spinner -->
        <div class="loading-animation">
          <div class="spinner-ring">
            <div class="spinner-ring-inner"></div>
          </div>
          <div class="flight-icon">
            <el-icon :size="size">
              <Promotion />
            </el-icon>
          </div>
        </div>
        
        <div class="loading-info">
          <h3 class="loading-title">{{ title || 'Loading' }}</h3>
          <p v-if="text" class="loading-text">{{ text }}</p>
          <div class="loading-dots">
            <span class="dot"></span>
            <span class="dot"></span>
            <span class="dot"></span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Promotion } from '@element-plus/icons-vue'

interface Props {
  visible: boolean
  title?: string
  text?: string
  fullscreen?: boolean
  size?: number
}

withDefaults(defineProps<Props>(), {
  title: '',
  text: '',
  fullscreen: false,
  size: 32
})
</script>

<style scoped>
.modern-loading-spinner {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 2000;
  animation: fadeIn 0.3s ease-out;
}

.modern-loading-spinner.fullscreen {
  position: fixed;
  z-index: 9999;
}

.spinner-container {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.spinner-backdrop {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(8px);
}

.fullscreen .spinner-backdrop {
  background: rgba(0, 0, 0, 0.4);
}

.spinner-content {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-xl);
  padding: var(--spacing-2xl);
  background: white;
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-xl);
  border: 1px solid var(--border-light);
  min-width: 280px;
  text-align: center;
}

.fullscreen .spinner-content {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
}

.loading-animation {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.spinner-ring {
  position: relative;
  width: 80px;
  height: 80px;
  border: 3px solid rgba(102, 126, 234, 0.1);
  border-radius: 50%;
  border-top-color: #667eea;
  animation: spin 1s linear infinite;
}

.spinner-ring-inner {
  position: absolute;
  top: -3px;
  left: -3px;
  right: -3px;
  bottom: -3px;
  border: 3px solid transparent;
  border-radius: 50%;
  border-right-color: #764ba2;
  animation: spin-reverse 0.8s linear infinite;
}

.flight-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #667eea;
  animation: pulse 2s ease-in-out infinite;
}

.loading-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
}

.loading-title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  background: var(--primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.loading-text {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 500;
}

.loading-dots {
  display: flex;
  gap: var(--spacing-xs);
  margin-top: var(--spacing-sm);
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #667eea;
  animation: dotPulse 1.4s ease-in-out infinite both;
}

.dot:nth-child(1) { animation-delay: -0.32s; }
.dot:nth-child(2) { animation-delay: -0.16s; }
.dot:nth-child(3) { animation-delay: 0s; }

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes spin-reverse {
  from {
    transform: rotate(360deg);
  }
  to {
    transform: rotate(0deg);
  }
}

@keyframes pulse {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 1;
  }
  50% {
    transform: translate(-50%, -50%) scale(1.1);
    opacity: 0.8;
  }
}

@keyframes dotPulse {
  0%, 80%, 100% {
    transform: scale(0.8);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

@media (max-width: 640px) {
  .spinner-content {
    min-width: 240px;
    padding: var(--spacing-lg);
    margin: var(--spacing-md);
  }
  
  .spinner-ring {
    width: 60px;
    height: 60px;
  }
  
  .loading-title {
    font-size: 18px;
  }
  
  .loading-text {
    font-size: 13px;
  }
}
</style>