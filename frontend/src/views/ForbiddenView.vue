<template>
  <div class="forbidden-view">
    <el-result
        icon="warning"
        title="403 - Access Denied"
        sub-title="You do not have permission to access this page"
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
.forbidden-view {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}
</style>
