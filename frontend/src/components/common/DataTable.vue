<template>
  <div class="data-table">
    <div class="table-header">
      <div class="table-title">
        <h3>{{ title }}</h3>
        <span class="table-count">{{ totalElements }} items</span>
      </div>
      <div class="table-actions">
        <el-input
            v-model="searchQuery"
            placeholder="Search..."
            :prefix-icon="Search"
            clearable
            @input="handleSearch"
            style="width: 250px; margin-right: 12px;"
        />
        <el-button type="primary" @click="$emit('create')">
          <el-icon><Plus /></el-icon>
          Add New
        </el-button>
      </div>
    </div>

    <el-table
        :data="data"
        v-loading="loading"
        stripe
        @sort-change="handleSortChange"
    >
      <slot />

      <el-table-column label="Actions" width="120" fixed="right">
        <template #default="{ row }">
          <el-button
              type="primary"
              size="small"
              plain
              @click="$emit('edit', row)"
          >
            Edit
          </el-button>
          <el-button
              type="danger"
              size="small"
              plain
              @click="handleDelete(row)"
          >
            Delete
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="table-pagination">
      <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalElements"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'

interface Props {
  title: string
  data: any[]
  loading?: boolean
  totalElements: number
  currentPage: number
  pageSize: number
}

interface Emits {
  (e: 'create'): void
  (e: 'edit', row: any): void
  (e: 'delete', row: any): void
  (e: 'search', query: string): void
  (e: 'page-change', page: number): void
  (e: 'size-change', size: number): void
  (e: 'sort-change', sort: any): void
}

const props = withDefaults(defineProps<Props>(), {
  loading: false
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
.data-table {
  background: white;
  border-radius: 6px;
  padding: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.table-title h3 {
  margin: 0;
  color: var(--el-text-color-primary);
}

.table-count {
  color: var(--el-text-color-secondary);
  font-size: 14px;
  margin-left: 8px;
}

.table-actions {
  display: flex;
  align-items: center;
}

.table-pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .table-header {
    flex-direction: column;
    gap: 16px;
  }

  .table-actions {
    width: 100%;
    justify-content: space-between;
  }
}
</style>