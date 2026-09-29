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
          placeholder="3-letter code (e.g., IST)"
          maxlength="3"
          style="text-transform: uppercase"
      />
    </el-form-item>

    <el-form-item label="ICAO Code" prop="icao">
      <el-input
          v-model="form.icao"
          placeholder="4-letter code (e.g., LTFM)"
          maxlength="4"
          style="text-transform: uppercase"
      />
    </el-form-item>

    <el-form-item label="Name" prop="name">
      <el-input v-model="form.name" placeholder="Airport name" />
    </el-form-item>

    <el-form-item label="City" prop="city">
      <el-input v-model="form.city" placeholder="City name" />
    </el-form-item>

    <el-form-item label="Country" prop="country">
      <el-input v-model="form.country" placeholder="Country name" />
    </el-form-item>

    <el-form-item label="Type" prop="type">
      <el-select v-model="form.type" placeholder="Select airport type">
        <el-option label="International" value="INTERNATIONAL" />
        <el-option label="Domestic" value="DOMESTIC" />
        <el-option label="Military" value="MILITARY" />
        <el-option label="Cargo Hub" value="CARGO_HUB" />
      </el-select>
    </el-form-item>

    <el-form-item label="Active" prop="active">
      <el-switch v-model="form.active" />
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import type { Airport, AirportRequest } from '@/types/api'

interface Props {
  airport?: Airport | null
}

interface Emits {
  (e: 'submit', data: AirportRequest): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const formRef = ref<FormInstance>()

const form = reactive({
  iata: '',
  icao: '',
  name: '',
  city: '',
  country: '',
  type: 'INTERNATIONAL' as const,
  active: true
})

const rules: FormRules = {
  iata: [
    { required: true, message: 'IATA code is required', trigger: 'blur' },
    { min: 3, max: 3, message: 'IATA code must be 3 characters', trigger: 'blur' }
  ],
  icao: [
    { required: true, message: 'ICAO code is required', trigger: 'blur' },
    { min: 4, max: 4, message: 'ICAO code must be 4 characters', trigger: 'blur' }
  ],
  name: [
    { required: true, message: 'Airport name is required', trigger: 'blur' }
  ],
  city: [
    { required: true, message: 'City is required', trigger: 'blur' }
  ],
  country: [
    { required: true, message: 'Country is required', trigger: 'blur' }
  ],
  type: [
    { required: true, message: 'Airport type is required', trigger: 'change' }
  ]
}

// Watch for airport prop changes
watch(() => props.airport, (airport) => {
  if (airport) {
    Object.assign(form, {
      iata: airport.iata,
      icao: airport.icao,
      name: airport.name,
      city: airport.city,
      country: airport.country,
      type: airport.type,
      active: airport.active
    })
  } else {
    // Reset form
    Object.assign(form, {
      iata: '',
      icao: '',
      name: '',
      city: '',
      country: '',
      type: 'INTERNATIONAL',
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