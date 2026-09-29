<template>
  <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="140px"
  >
    <el-form-item label="Username" prop="username">
      <el-input v-model="form.username" placeholder="Username" />
    </el-form-item>

    <el-form-item label="Full Name" prop="fullName">
      <el-input v-model="form.fullName" placeholder="Full name" />
    </el-form-item>

    <el-form-item label="Email" prop="email">
      <el-input v-model="form.email" placeholder="Email" />
    </el-form-item>

    <el-form-item label="Role" prop="role">
      <el-select v-model="form.role" placeholder="Select role">
        <el-option label="Admin" value="ADMIN" />
        <el-option label="Operator" value="OPERATOR" />
        <el-option label="Viewer" value="VIEWER" />
      </el-select>
    </el-form-item>

    <el-form-item label="Password" prop="password">
      <el-input
          v-model="form.password"
          type="password"
          show-password
          :placeholder="isEdit ? 'Leave blank to keep current password' : 'Password (min 8 characters)'"
      />
    </el-form-item>

    <el-form-item label="Active" prop="active">
      <el-switch v-model="form.active" />
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import type { User, UserRequest, UserRole } from '@/types/api'

interface Props {
  user?: User | null
}

interface Emits {
  (e: 'submit', data: UserRequest): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const formRef = ref<FormInstance>()
const isEdit = computed(() => !!props.user)

const form = reactive({
  username: '',
  fullName: '',
  email: '',
  role: 'VIEWER' as UserRole,
  password: '',
  active: true
})

const rules: FormRules = {
  username: [
    { required: true, message: 'Username is required', trigger: 'blur' },
    { min: 3, max: 50, message: 'Username must be between 3 and 50 characters', trigger: 'blur' }
  ],
  fullName: [
    { required: true, message: 'Full name is required', trigger: 'blur' }
  ],
  email: [
    { required: true, message: 'Email is required', trigger: 'blur' },
    { type: 'email', message: 'Email must be valid', trigger: 'blur' }
  ],
  role: [
    { required: true, message: 'Role is required', trigger: 'change' }
  ],
  password: [
    {
      validator: (_rule, value, callback) => {
        if (!isEdit.value && (!value || value.length < 8)) {
          callback(new Error('Password must be at least 8 characters'))
        } else if (value && value.length > 0 && value.length < 8) {
          callback(new Error('Password must be at least 8 characters'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

watch(() => props.user, (user) => {
  if (user) {
    Object.assign(form, {
      username: user.username,
      fullName: user.fullName,
      email: user.email,
      role: user.role,
      password: '',
      active: user.active
    })
  } else {
    Object.assign(form, {
      username: '',
      fullName: '',
      email: '',
      role: 'VIEWER',
      password: '',
      active: true
    })
  }
}, { immediate: true })

const validate = async () => {
  if (!formRef.value) return false

  try {
    await formRef.value.validate()

    const data: UserRequest = {
      username: form.username,
      email: form.email,
      fullName: form.fullName,
      role: form.role,
      active: form.active
    }
    if (form.password) {
      data.password = form.password
    }

    emit('submit', data)
    return true
  } catch {
    return false
  }
}

defineExpose({ validate })
</script>
