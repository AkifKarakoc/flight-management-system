<template>
  <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="140px"
  >
    <el-form-item label="Registration" prop="registrationNumber">
      <el-input
          v-model="form.registrationNumber"
          placeholder="e.g., TC-JRO"
          style="text-transform: uppercase"
      />
    </el-form-item>

    <el-form-item label="Model" prop="model">
      <el-select v-model="form.model" placeholder="Select aircraft model">
        <el-option label="Airbus A320" value="A320" />
        <el-option label="Airbus A321" value="A321" />
        <el-option label="Airbus A330" value="A330" />
        <el-option label="Airbus A350" value="A350" />
        <el-option label="Boeing 737" value="B737" />
        <el-option label="Boeing 747" value="B747" />
        <el-option label="Boeing 777" value="B777" />
        <el-option label="Boeing 787" value="B787" />
        <el-option label="Embraer E190" value="E190" />
        <el-option label="ATR 72" value="ATR72" />
        <el-option label="Other" value="OTHER" />
      </el-select>
    </el-form-item>

    <el-form-item label="Capacity" prop="capacity">
      <el-input-number
          v-model="form.capacity"
          :min="1"
          :max="900"
          placeholder="Passenger capacity"
      />
    </el-form-item>

    <el-form-item label="Airline" prop="airlineId">
      <el-select
          v-model="form.airlineId"
          placeholder="Select airline"
          filterable
          @focus="loadAirlines"
      >
        <el-option
            v-for="airline in airlines"
            :key="airline.id"
            :label="`${airline.iata} - ${airline.name}`"
            :value="airline.id"
        />
      </el-select>
    </el-form-item>

    <el-form-item label="Active" prop="active">
      <el-switch v-model="form.active" />
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import type { Aircraft, Airline, AircraftRequest } from '@/types/api'
import { useReferenceStore } from '@/stores/reference'

interface Props {
  aircraft?: Aircraft | null
}

interface Emits {
  (e: 'submit', data: AircraftRequest): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const formRef = ref<FormInstance>()
const referenceStore = useReferenceStore()
const airlines = ref<Airline[]>([])

const form = reactive({
  registrationNumber: '',
  model: '',
  capacity: 180,
  airlineId: undefined as number | undefined,
  active: true
})

const rules: FormRules = {
  registrationNumber: [
    { required: true, message: 'Registration number is required', trigger: 'blur' }
  ],
  model: [
    { required: true, message: 'Aircraft model is required', trigger: 'change' }
  ],
  capacity: [
    { required: true, message: 'Capacity is required', trigger: 'blur' },
    { type: 'number', min: 1, max: 900, message: 'Capacity must be between 1 and 900', trigger: 'blur' }
  ],
  airlineId: [
    { required: true, message: 'Airline is required', trigger: 'change' }
  ]
}

const loadAirlines = async () => {
  if (airlines.value.length === 0) {
    airlines.value = await referenceStore.loadAirlines()
  }
}

// Watch for aircraft prop changes
watch(() => props.aircraft, (aircraft) => {
  if (aircraft) {
    Object.assign(form, {
      registrationNumber: aircraft.registrationNumber,
      model: aircraft.model,
      capacity: aircraft.capacity,
      airlineId: aircraft.airlineId,
      active: aircraft.active
    })
  } else {
    // Reset form
    Object.assign(form, {
      registrationNumber: '',
      model: '',
      capacity: 180,
      airlineId: undefined,
      active: true
    })
  }
}, { immediate: true })

// Auto uppercase registration
watch(() => form.registrationNumber, (val) => {
  form.registrationNumber = val.toUpperCase()
})

const validate = async () => {
  if (!formRef.value) return false

  try {
    await formRef.value.validate()
    emit('submit', { ...form, airlineId: form.airlineId! })
    return true
  } catch {
    return false
  }
}

onMounted(() => {
  loadAirlines()
})

defineExpose({ validate })
</script>