<template>
  <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
  >
    <el-form-item label="IATA Code" prop="iata">
      <el-input
          v-model="form.iata"
          placeholder="2-letter code (e.g., TK)"
          maxlength="2"
          style="text-transform: uppercase"
      />
    </el-form-item>

    <el-form-item label="ICAO Code" prop="icao">
      <el-input
          v-model="form.icao"
          placeholder="3-letter code (e.g., THY)"
          maxlength="3"
          style="text-transform: uppercase"
      />
    </el-form-item>

    <el-form-item label="Name" prop="name">
      <el-input v-model="form.name" placeholder="Airline name" />
    </el-form-item>

    <el-form-item label="Logo URL" prop="logo">
      <el-input v-model="form.logo" placeholder="Logo URL (optional)" />
    </el-form-item>

    <el-form-item label="Country" prop="country">
      <el-input v-model="form.country" placeholder="Country name" />
    </el-form-item>

    <el-form-item label="Active" prop="active">
      <el-switch v-model="form.active" />
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import type { Airline, AirlineRequest } from '@/types/api'

interface Props {
  airline?: Airline | null
}

interface Emits {
  (e: 'submit', data: AirlineRequest): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const formRef = ref<FormInstance>()

const form = reactive({
  iata: '',
  icao: '',
  name: '',
  logo: '',
  country: '',
  active: true
})

const rules: FormRules = {
  iata: [
    { required: true, message: 'IATA code is required', trigger: 'blur' },
    { min: 2, max: 2, message: 'IATA code must be 2 characters', trigger: 'blur' }
  ],
  icao: [
    { required: true, message: 'ICAO code is required', trigger: 'blur' },
    { min: 3, max: 3, message: 'ICAO code must be 3 characters', trigger: 'blur' }
  ],
  name: [
    { required: true, message: 'Airline name is required', trigger: 'blur' }
  ],
  country: [
    { required: true, message: 'Country is required', trigger: 'blur' }
  ]
}

// Watch for airline prop changes
watch(() => props.airline, (airline) => {
  if (airline) {
    Object.assign(form, {
      iata: airline.iata,
      icao: airline.icao,
      name: airline.name,
      logo: airline.logo || '',
      country: airline.country,
      active: airline.active
    })
  } else {
    // Reset form
    Object.assign(form, {
      iata: '',
      icao: '',
      name: '',
      logo: '',
      country: '',
      active: true
    })
  }
}, { immediate: true })

// Auto uppercase IATA/ICAO
watch(() => form.iata, (val) => {
  form.iata = val.toUpperCase()
})

watch(() => form.icao, (val) => {
  form.icao = val.toUpperCase()
})

const validate = async () => {
  if (!formRef.value) return false

  try {
    await formRef.value.validate()
    emit('submit', { ...form })
    return true
  } catch {
    return false
  }
}

defineExpose({ validate })
</script>