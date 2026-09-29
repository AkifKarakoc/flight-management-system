<template>
  <div class="modern-data-table glass-effect">
    <div class="table-hero">
      <div class="table-header-section">
        <div class="table-title-section">
          <div class="title-icon">
            <el-icon size="20"><Grid /></el-icon>
          </div>
          <div class="title-content">
            <h2>{{ title }}</h2>
            <p class="table-subtitle">
              {{ totalElements }} {{ totalElements === 1 ? 'item' : 'items' }} total
              <span v-if="filteredCount !== totalElements" class="filtered-count">
                ({{ filteredCount }} filtered)
              </span>
            </p>
          </div>
        </div>
        
        <div class="table-controls">
          <div class="search-container">
            <el-input
                v-model="searchQuery"
                placeholder="Search records..."
                :prefix-icon="Search"
                clearable
                @input="handleSearch"
                class="modern-search"
                size="default"
            />
          </div>
          
          <div class="action-buttons">
            <el-tooltip content="Refresh data" placement="top">
              <el-button circle class="refresh-btn" @click="$emit('refresh')">
                <el-icon><Refresh /></el-icon>
              </el-button>
            </el-tooltip>
            
            <el-button v-if="canWrite" type="primary" @click="$emit('create')" class="create-btn">
              <el-icon><Plus /></el-icon>
              <span class="btn-text">Add New</span>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="table-container">
      <el-table
          :data="data"
          v-loading="loading"
          class="modern-table"
          @sort-change="handleSortChange"
          :empty-text="emptyText"
          element-loading-text="Loading data..."
          element-loading-spinner="el-icon-loading"
      >
        <slot />

        <el-table-column v-if="canWrite && showRowActions" label="Actions" width="140" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons-column">
              <el-tooltip content="Edit" placement="top">
                <el-button
                    circle
                    size="small"
                    class="edit-btn"
                    @click="$emit('edit', row)"
                >
                  <el-icon><Edit /></el-icon>
                </el-button>
              </el-tooltip>
              
              <el-tooltip content="Delete" placement="top">
                <el-button
                    circle
                    size="small"
                    class="delete-btn"
                    @click="handleDelete(row)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
              
              <slot name="row-actions" :row="row" />
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="table-footer">
      <div class="pagination-info">
        <span class="showing-text">
          Showing {{ (currentPage - 1) * pageSize + 1 }} to 
          {{ Math.min(currentPage * pageSize, totalElements) }} of 
          {{ totalElements }} entries
        </span>
      </div>
      
      <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalElements"
          layout="sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
          class="modern-pagination"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { 
  Search, Plus, Grid, Refresh, Edit, Delete 
} from '@element-plus/icons-vue'

interface Props {
  title: string
  data: any[]
  loading?: boolean
  totalElements: number
  currentPage: number
  pageSize: number
  emptyText?: string
  filteredCount?: number
  canWrite?: boolean
  showRowActions?: boolean
}

interface Emits {
  (e: 'create'): void
  (e: 'edit', row: any): void
  (e: 'delete', row: any): void
  (e: 'search', query: string): void
  (e: 'page-change', page: number): void
  (e: 'size-change', size: number): void
  (e: 'sort-change', sort: any): void
  (e: 'refresh'): void
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  emptyText: 'No data available',
  filteredCount: undefined,
  canWrite: true,
  showRowActions: true
})

const emit = defineEmits<Emits>()

const searchQuery = ref('')

const handleSearch = () => {
  emit('search', searchQuery.value)
}

const handlePageChange = (page: number) => {
  emit('page-change', page)
}

const handleSizeChange = (size: number) => {
  emit('size-change', size)
}

const handleSortChange = (sort: any) => {
  emit('sort-change', sort)
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(
        `Are you sure you want to delete this item?`,
        'Confirm Delete',
        {
          type: 'warning',
          confirmButtonText: 'Delete',
          cancelButtonText: 'Cancel'
        }
    )

    emit('delete', row)
  } catch {
    // User cancelled
  }
}
</script>

<style scoped>
.modern-data-table {
  border-radius: var(--radius-xl);
  padding: 0;
  overflow: hidden;
  animation: slideUp 0.6s ease-out;
}

.table-hero {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.08) 0%, rgba(118, 75, 162, 0.08) 100%);
  padding: var(--spacing-xl);
  border-bottom: 1px solid #e5e7eb;
}

.table-header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--spacing-lg);
}

.table-title-section {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.title-icon {
  width: 48px;
  height: 48px;
  background: var(--primary-gradient);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: var(--shadow-sm);
}

.title-content h2 {
  margin: 0 0 var(--spacing-xs) 0;
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
}

.table-subtitle {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.filtered-count {
  color: #667eea;
  font-weight: 600;
}

.table-controls {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  flex-wrap: wrap;
}

.search-container {
  min-width: 280px;
}

.modern-search :deep(.el-input__wrapper) {
  border-radius: var(--radius-md);
  border: 2px solid #e5e7eb;
  background: white;
  transition: all var(--transition-normal);
}

.modern-search :deep(.el-input__wrapper:hover) {
  border-color: #667eea;
  box-shadow: var(--shadow-sm);
}

.modern-search :deep(.el-input__wrapper.is-focus) {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.refresh-btn {
  background: #f3f4f6;
  border: none;
  color: #6b7280;
  transition: all var(--transition-normal);
}

.refresh-btn:hover {
  background: #667eea;
  color: white;
  transform: scale(1.05);
}

.create-btn {
  background: var(--primary-gradient);
  border: none;
  border-radius: var(--radius-md);
  font-weight: 600;
  padding: 12px 20px;
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-normal);
}

.create-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.table-container {
  padding: var(--spacing-lg);
}

.modern-table {
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.modern-table :deep(.el-table__header) {
  background: var(--bg-secondary);
}

.modern-table :deep(.el-table th) {
  background: var(--bg-secondary);
  font-weight: 600;
  color: var(--text-primary);
  border-bottom: 2px solid #e5e7eb;
}

.modern-table :deep(.el-table tbody tr:hover) {
  background: rgba(102, 126, 234, 0.04);
}

.modern-table :deep(.el-table__row) {
  transition: background-color var(--transition-normal);
}

.action-buttons-column {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-xs);
}

.edit-btn {
  background: rgba(34, 197, 94, 0.1);
  border: 1px solid rgba(34, 197, 94, 0.2);
  color: #22c55e;
  transition: all var(--transition-normal);
}

.edit-btn:hover {
  background: #22c55e;
  color: white;
  transform: scale(1.1);
}

.delete-btn {
  background: rgba(239, 68, 68, 0.1);
  border: 1px solid rgba(239, 68, 68, 0.2);
  color: #ef4444;
  transition: all var(--transition-normal);
}

.delete-btn:hover {
  background: #ef4444;
  color: white;
  transform: scale(1.1);
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-lg) var(--spacing-xl);
  background: var(--bg-secondary);
  border-top: 1px solid #e5e7eb;
  flex-wrap: wrap;
  gap: var(--spacing-md);
}

.pagination-info {
  display: flex;
  align-items: center;
}

.showing-text {
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 500;
}

.modern-pagination :deep(.el-pagination) {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.modern-pagination :deep(.el-pager li) {
  border-radius: var(--radius-sm);
  transition: all var(--transition-normal);
}

.modern-pagination :deep(.el-pager li.is-active) {
  background: var(--primary-gradient);
  color: white;
}

.modern-pagination :deep(.btn-prev),
.modern-pagination :deep(.btn-next) {
  border-radius: var(--radius-sm);
  transition: all var(--transition-normal);
}

.modern-pagination :deep(.btn-prev:hover),
.modern-pagination :deep(.btn-next:hover) {
  background: var(--primary-gradient);
  color: white;
}

@media (max-width: 1200px) {
  .table-header-section {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .table-controls {
    width: 100%;
    justify-content: space-between;
  }
}

@media (max-width: 768px) {
  .table-hero {
    padding: var(--spacing-lg);
  }
  
  .title-icon {
    width: 40px;
    height: 40px;
  }
  
  .title-content h2 {
    font-size: 20px;
  }
  
  .search-container {
    min-width: 200px;
    flex: 1;
  }
  
  .table-controls {
    flex-direction: column;
    width: 100%;
    gap: var(--spacing-md);
  }
  
  .action-buttons {
    width: 100%;
    justify-content: space-between;
  }
  
  .create-btn .btn-text {
    display: none;
  }
  
  .table-container {
    padding: var(--spacing-md);
  }
  
  .table-footer {
    flex-direction: column;
    gap: var(--spacing-md);
    align-items: center;
    text-align: center;
  }
}

@media (max-width: 480px) {
  .modern-data-table {
    margin: 0 -var(--spacing-md);
  }
  
  .table-hero {
    padding: var(--spacing-md);
  }
  
  .title-content h2 {
    font-size: 18px;
  }
  
  .table-container {
    padding: var(--spacing-sm);
  }
}
</style>