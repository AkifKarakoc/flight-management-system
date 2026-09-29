<template>
  <div class="users-view">
    <div class="page-header">
      <div class="header-title">
        <h2>User Management</h2>
        <p>Manage system users and their authorizations</p>
      </div>
      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        Add New User
      </el-button>
    </div>

    <el-table :data="users" v-loading="loading" class="users-table">
      <el-table-column label="Username" min-width="160">
        <template #default="{ row }">
          <div class="username-cell">
            <span>{{ row.username }}</span>
            <el-tag v-if="row.isSuperAdmin" size="small" type="danger" effect="dark">Super Admin</el-tag>
          </div>
        </template>
      </el-table-column>

      <el-table-column prop="fullName" label="Full Name" min-width="180" />

      <el-table-column prop="email" label="Email" min-width="220" />

      <el-table-column label="Role" width="120">
        <template #default="{ row }">
          <el-tag :type="roleTagType(row.role)" size="small">{{ row.role }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="Status" width="110">
        <template #default="{ row }">
          <el-tag :type="row.active ? 'success' : 'info'" size="small">
            {{ row.active ? 'Active' : 'Inactive' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="Actions" width="240" fixed="right">
        <template #default="{ row }">
          <div v-if="!row.isSuperAdmin" class="row-actions">
            <el-button size="small" @click="openEditDialog(row)">Edit</el-button>
            <el-button
                size="small"
                :type="row.active ? 'warning' : 'success'"
                @click="toggleActive(row)"
            >
              {{ row.active ? 'Deactivate' : 'Activate' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">Delete</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <FormDialog
        :visible="dialogVisible"
        :title="isEdit ? 'Edit User' : 'Create User'"
        :loading="dialogLoading"
        width="520px"
        @close="closeDialog"
        @submit="handleSubmit"
    >
      <UserForm
          ref="userFormRef"
          :user="selectedUser"
          @submit="submitForm"
      />
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { usersApi } from '@/api/users'
import FormDialog from '@/components/common/FormDialog.vue'
import UserForm from '@/components/forms/UserForm.vue'
import { getErrorMessage } from '@/utils/error'
import type { User, UserRequest } from '@/types/api'

const users = ref<User[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const selectedUser = ref<User | null>(null)
const userFormRef = ref()

const loadUsers = async () => {
  loading.value = true
  try {
    const { data } = await usersApi.getAll()
    users.value = data
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to load users'))
    console.error(error)
  } finally {
    loading.value = false
  }
}

const roleTagType = (role: string) => {
  switch (role) {
    case 'SUPER_ADMIN':
    case 'ADMIN': return 'danger'
    case 'OPERATOR': return 'warning'
    case 'VIEWER': return 'info'
    default: return ''
  }
}

const openCreateDialog = () => {
  isEdit.value = false
  selectedUser.value = null
  dialogVisible.value = true
}

const openEditDialog = (user: User) => {
  isEdit.value = true
  selectedUser.value = user
  dialogVisible.value = true
}

const closeDialog = () => {
  dialogVisible.value = false
  selectedUser.value = null
}

const handleSubmit = async () => {
  if (userFormRef.value) {
    await userFormRef.value.validate()
  }
}

const submitForm = async (data: UserRequest) => {
  dialogLoading.value = true
  try {
    if (isEdit.value && selectedUser.value) {
      await usersApi.update(selectedUser.value.id, data)
      ElMessage.success('User updated successfully')
    } else {
      await usersApi.create(data)
      ElMessage.success('User created successfully')
    }

    closeDialog()
    await loadUsers()
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to save user'))
    console.error(error)
  } finally {
    dialogLoading.value = false
  }
}

const toggleActive = async (user: User) => {
  try {
    if (user.active) {
      await usersApi.deactivate(user.id)
      ElMessage.success('User deactivated')
    } else {
      await usersApi.update(user.id, {
        username: user.username,
        email: user.email,
        fullName: user.fullName,
        role: user.role,
        active: true
      })
      ElMessage.success('User activated')
    }

    await loadUsers()
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to update user'))
    console.error(error)
  }
}

const handleDelete = async (user: User) => {
  try {
    await ElMessageBox.confirm(
        `Are you sure you want to delete user "${user.username}"?`,
        'Confirm Delete',
        {
          type: 'warning',
          confirmButtonText: 'Delete',
          cancelButtonText: 'Cancel'
        }
    )
  } catch {
    return
  }

  try {
    await usersApi.delete(user.id)
    ElMessage.success('User deleted')
    await loadUsers()
  } catch (error) {
    ElMessage.error(getErrorMessage(error, 'Failed to delete user'))
    console.error(error)
  }
}

onMounted(loadUsers)
</script>

<style scoped>
.users-view {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-title h2 {
  margin: 0 0 4px 0;
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
}

.header-title p {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
}

.users-table {
  width: 100%;
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.username-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.row-actions {
  display: flex;
  gap: 8px;
}
</style>
