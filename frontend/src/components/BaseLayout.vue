<template>
  <el-container>
    <el-header class="header">
      <div class="header-left">
        <h3>Flight Management System</h3>
      </div>
      <div class="header-right">
        <span class="user-info">{{ authStore.user?.fullName }}</span>
        <el-button @click="handleLogout" type="danger" plain>
          Logout
        </el-button>
      </div>
    </el-header>

    <el-container>
      <el-aside class="sidebar" width="200px">
        <el-menu
            :default-active="$route.path"
            router
            class="sidebar-menu"
        >
          <el-menu-item index="/">
            <el-icon><House /></el-icon>
            <span>Dashboard</span>
          </el-menu-item>

          <el-sub-menu index="reference">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>Reference Data</span>
            </template>
            <el-menu-item index="/airports">Airports</el-menu-item>
            <el-menu-item index="/airlines">Airlines</el-menu-item>
            <el-menu-item index="/aircraft">Aircraft</el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/routes">
            <el-icon><Guide /></el-icon>
            <span>Routes</span>
          </el-menu-item>

          <el-menu-item index="/flights">
            <el-icon><Promotion /></el-icon>
            <span>Flights</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { House, Document, Guide, Promotion } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('Are you sure you want to logout?', 'Confirm', {
      type: 'warning'
    })

    authStore.logout()
    router.push('/login')
  } catch {
    // User cancelled
  }
}
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: var(--el-color-primary);
  color: white;
  padding: 0 20px;
}

.header h3 {
  margin: 0;
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  font-weight: 500;
}

.sidebar {
  background: var(--el-bg-color-page);
  border-right: 1px solid var(--el-border-color);
}

.sidebar-menu {
  border: none;
  height: 100%;
}

.main-content {
  padding: 20px;
  background: var(--el-bg-color-page);
}
</style>