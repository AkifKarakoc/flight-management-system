<template>
  <el-container class="layout-container">
    <el-header class="modern-header">
      <div class="header-content">
        <div class="header-left">
          <div class="brand-section">
            <div class="brand-icon">
              <el-icon size="24"><Promotion /></el-icon>
            </div>
            <div class="brand-text">
              <h3>Flight Management</h3>
              <span class="brand-subtitle">Professional</span>
            </div>
          </div>
        </div>
        
        <div class="header-center">
          <div class="sidebar-toggle">
            <el-button 
              @click="toggleSidebar" 
              circle 
              size="small" 
              class="toggle-button"
            >
              <el-icon><Fold v-if="!sidebarCollapsed" /><Expand v-else /></el-icon>
            </el-button>
          </div>
          <div class="search-container">
            <el-input
              placeholder="Quick search..."
              :prefix-icon="Search"
              size="small"
              class="header-search"
            />
          </div>
        </div>
        
        <div class="header-right">
          <div class="user-section">
            <div class="user-avatar">
              <el-icon size="20"><User /></el-icon>
            </div>
            <div class="user-details">
              <span class="user-name">{{ authStore.user?.fullName || 'User' }}</span>
              <span class="user-role">Administrator</span>
            </div>
          </div>
          
          <el-dropdown trigger="click" class="user-dropdown">
            <el-button circle size="small" class="profile-button">
              <el-icon><Setting /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>
                  <el-icon><User /></el-icon>
                  Profile
                </el-dropdown-item>
                <el-dropdown-item>
                  <el-icon><Setting /></el-icon>
                  Settings
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  Logout
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>

    <el-container>
      <el-aside 
        class="modern-sidebar" 
        :width="sidebarCollapsed ? '80px' : '280px'"
        :class="{ 'collapsed': sidebarCollapsed }"
      >
        <div class="sidebar-content">
          <el-menu
              :default-active="$route.path"
              router
              class="modern-menu"
              :collapse="sidebarCollapsed"
              :collapse-transition="true"
          >
            <div class="menu-section" v-if="!sidebarCollapsed">
              <div class="section-title">Main</div>
            </div>
            <el-menu-item index="/" class="menu-item-custom">
              <el-icon><House /></el-icon>
              <template #title>Dashboard</template>
            </el-menu-item>

            <div class="menu-section" v-if="!sidebarCollapsed">
              <div class="section-title">Operations</div>
            </div>
            <el-menu-item index="/flights" class="menu-item-custom">
              <el-icon><Promotion /></el-icon>
              <template #title>Flights</template>
            </el-menu-item>

            <el-menu-item index="/routes" class="menu-item-custom">
              <el-icon><Guide /></el-icon>
              <template #title>Routes</template>
            </el-menu-item>

            <div class="menu-section" v-if="!sidebarCollapsed">
              <div class="section-title">Reference Data</div>
            </div>
            <el-menu-item index="/airports" class="menu-item-custom">
              <el-icon><Location /></el-icon>
              <template #title>Airports</template>
            </el-menu-item>

            <el-menu-item index="/airlines" class="menu-item-custom">
              <el-icon><TrophyBase /></el-icon>
              <template #title>Airlines</template>
            </el-menu-item>

            <el-menu-item index="/aircraft" class="menu-item-custom">
              <el-icon><Van /></el-icon>
              <template #title>Aircraft</template>
            </el-menu-item>
          </el-menu>
        </div>
      </el-aside>

      <el-main class="modern-main">
        <div class="main-wrapper">
          <router-view v-slot="{ Component }">
            <transition name="page-fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { 
  House, Document, Guide, Promotion, User, Setting, 
  SwitchButton, Search, Location, TrophyBase, Van,
  Fold, Expand
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

// Sidebar state
const sidebarCollapsed = ref(false)

const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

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
.layout-container {
  height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.modern-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  z-index: 100;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 100%;
}

.brand-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.brand-text h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1.2;
}

.brand-subtitle {
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
}

.header-center {
  flex: 1;
  max-width: 400px;
  margin: 0 40px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.sidebar-toggle {
  display: flex;
  align-items: center;
}

.toggle-button {
  background: #f3f4f6;
  border: none;
  color: #6b7280;
  transition: all 0.3s ease;
}

.toggle-button:hover {
  background: #667eea;
  color: white;
  transform: scale(1.05);
}

.search-container {
  flex: 1;
}

.header-search :deep(.el-input__wrapper) {
  border-radius: 24px;
  background: #f3f4f6;
  border: 1px solid transparent;
  transition: all 0.3s ease;
}

.header-search :deep(.el-input__wrapper:hover) {
  background: white;
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.1);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.2;
}

.user-role {
  font-size: 12px;
  color: #6b7280;
}

.profile-button {
  background: #f3f4f6;
  border: none;
  color: #6b7280;
  transition: all 0.3s ease;
}

.profile-button:hover {
  background: #667eea;
  color: white;
  transform: scale(1.05);
}

.modern-sidebar {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-right: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 4px 0 24px rgba(0, 0, 0, 0.06);
  transition: width 0.3s ease;
}

.modern-sidebar.collapsed {
  box-shadow: 2px 0 16px rgba(0, 0, 0, 0.06);
}

.sidebar-content {
  padding: 24px 0;
}

.menu-section {
  margin-bottom: 32px;
}

.section-title {
  padding: 0 24px 12px;
  font-size: 12px;
  font-weight: 700;
  color: #9ca3af;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.modern-menu {
  border: none;
  background: transparent;
}

.menu-item-custom {
  margin: 0 16px 8px;
  border-radius: 12px;
  transition: all 0.3s ease;
  background: transparent !important;
}

.menu-item-custom:hover {
  background: rgba(102, 126, 234, 0.1) !important;
}

.modern-sidebar:not(.collapsed) .menu-item-custom:hover {
  transform: translateX(4px);
}

.menu-item-custom.is-active {
  background: linear-gradient(135deg, #667eea, #764ba2) !important;
  color: white !important;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.modern-sidebar:not(.collapsed) .menu-item-custom.is-active {
  transform: translateX(4px);
}

.modern-sidebar.collapsed .menu-item-custom {
  margin: 0 8px 8px;
  justify-content: center;
}

.modern-sidebar.collapsed .menu-item-custom .el-icon {
  margin-right: 0 !important;
}

.modern-main {
  padding: 0;
  background: transparent;
}

.main-wrapper {
  padding: 24px;
  min-height: calc(100vh - 60px);
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: all 0.3s ease;
}

.page-fade-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.page-fade-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }
  
  .header-center {
    display: none;
  }
  
  .brand-text h3 {
    font-size: 16px;
  }
  
  .user-details {
    display: none;
  }
  
  .modern-sidebar {
    width: 240px !important;
  }
  
  .main-wrapper {
    padding: 16px;
  }
}
</style>