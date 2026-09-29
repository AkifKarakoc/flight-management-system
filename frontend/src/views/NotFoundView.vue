<template>
  <div class="not-found-view">
    <el-result
        icon="error"
        title="404 - Page Not Found"
        sub-title="The page you are looking for does not exist"
    >
      <template #extra>
        <el-button type="primary" @click="goHome">
          <el-icon><House /></el-icon>
          Go to Dashboard
        </el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { House } from '@element-plus/icons-vue'

const router = useRouter()

const goHome = () => {
  router.push('/')
}
</script>

<style scoped>
.not-found-view {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}
</style>
