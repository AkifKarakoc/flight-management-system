<template>
  <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="150px"
  >
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="Flight Number" prop="flightNumber">
          <el-input
              v-model="form.flightNumber"
              placeholder="e.g., TK001"
              style="text-transform: uppercase"
          />
        </el-form-item>
      </el-col>

      <el-col :span="12">
        <el-form-item label="Flight Date" prop="flightDate">
          <el-date-picker
              v-model="form.flightDate"
              type="date"
              placeholder="Select flight date"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
              :disabled-date="disabledDate"
          />
        </el-form-item>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="Airline" prop="airlineId">
          <el-select
              v-model="form.airlineId"
              placeholder="Select airline"
              filterable
              @focus="loadAirlines"
              @change="handleAirlineChange"
          >
            <el-option
                v-for="airline in airlines"
                :key="airline.id"
                :label="`${airline.iata} - ${airline.name}`"
                :value="airline.id"
            />
          </el-select>
        </el-form-item>
      </el-col>

      <el-col :span="12">
        <el-form-item label="Aircraft" prop="aircraftId">
          <el-select
              v-model="form.aircraftId"
              placeholder="Select aircraft"
              filterable
              :disabled="!form.airlineId"
          >
            <el-option
                v-for="aircraft in availableAircraft"
                :key="aircraft.id"
                :label="`${aircraft.registrationNumber} (${aircraft.model})`"
                :value="aircraft.id"
            />
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>

    <el-form-item label="Route" prop="routeId">
      <el-select
          v-model="form.routeId"
          placeholder="Select route"
          filterable
          @focus="loadRoutes"
      >
        <el-option
            v-for="route in routes"
            :key="route.id"
            :label="route.name"
            :value="route.id"
        >
          <div class="route-option">
            <span class="route-name">{{ route.name }}</span>
            <span class="route-path" v-if="route.originAirport && route.destinationAirport">
              {{ route.originAirport.iata }} → {{ route.destinationAirport.iata }}
            </span>
            <span class="route-path" v-else>
              Loading airports...
            </span>
          </div>
        </el-option>
      </el-select>
    </el-form-item>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="Scheduled Departure" prop="scheduledDeparture">
          <el-time-picker
              v-model="form.scheduledDeparture"
              format="HH:mm"
              placeholder="Select departure time"
              style="width: 100%"
          />
        </el-form-item>
      </el-col>

      <el-col :span="12">
        <el-form-item label="Scheduled Arrival" prop="scheduledArrival">
          <el-time-picker
              v-model="form.scheduledArrival"
              format="HH:mm"
              placeholder="Select arrival time"
              style="width: 100%"
          />
        </el-form-item>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="Actual Departure" prop="actualDeparture">
          <el-time-picker
              v-model="form.actualDeparture"
              format="HH:mm"
              placeholder="Actual departure time (optional)"
              style="width: 100%"
              clearable
          />
        </el-form-item>
      </el-col>

      <el-col :span="12">
        <el-form-item label="Actual Arrival" prop="actualArrival">
          <el-time-picker
              v-model="form.actualArrival"
              format="HH:mm"
              placeholder="Actual arrival time (optional)"
              style="width: 100%"
              clearable
          />
        </el-form-item>
      </el-col>
    </el-row>

    <el-form-item label="Status" prop="status">
      <el-select v-model="form.status" placeholder="Select flight status">
        <el-option label="Scheduled" value="SCHEDULED" />
        <el-option label="Delayed" value="DELAYED" />
        <el-option label="Departed" value="DEPARTED" />
        <el-option label="En Route" value="EN_ROUTE" />
        <el-option label="Arrived" value="ARRIVED" />
        <el-option label="Cancelled" value="CANCELLED" />
      </el-select>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted, computed } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import type {Flight, Airline, Aircraft, Route, FlightRequest} from '@/types/api'
import { useReferenceStore } from '@/stores/reference'
import { useRouteStore } from '@/stores/routes'

interface Props {
  flight?: Flight | null
}

interface Emits {
  (e: 'submit', data: FlightRequest): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const formRef = ref<FormInstance>()
const referenceStore = useReferenceStore()
const routeStore = useRouteStore()

const airlines = ref<Airline[]>([])
const aircraft = ref<Aircraft[]>([])
const routes = ref<Route[]>([])

const form = reactive({
  flightNumber: '',
  airlineId: undefined as number | undefined,
  aircraftId: undefined as number | undefined,
  routeId: undefined as number | undefined,
  flightDate: '',
  scheduledDeparture: '',
  scheduledArrival: '',
  actualDeparture: '',
  actualArrival: '',
  status: 'SCHEDULED' as const
})

const availableAircraft = computed(() => {
  if (!form.airlineId) return []
  return aircraft.value.filter(a => a.airlineId === form.airlineId)
})

const rules: FormRules = {
  flightNumber: [
    { required: true, message: 'Flight number is required', trigger: 'blur' }
  ],
  airlineId: [
    { required: true, message: 'Airline is required', trigger: 'change' }
  ],
  aircraftId: [
    { required: true, message: 'Aircraft is required', trigger: 'change' }
  ],
  routeId: [
    { required: true, message: 'Route is required', trigger: 'change' }
  ],
  flightDate: [
    { required: true, message: 'Flight date is required', trigger: 'change' }
  ],
  scheduledDeparture: [
    { required: true, message: 'Scheduled departure is required', trigger: 'change' }
  ],
  scheduledArrival: [
    { required: true, message: 'Scheduled arrival is required', trigger: 'change' }
  ],
  status: [
    { required: true, message: 'Flight status is required', trigger: 'change' }
  ]
}

const loadAirlines = async () => {
  if (airlines.value.length === 0) {
    airlines.value = await referenceStore.loadAirlines()
  }
}

const loadRoutes = async () => {
  if (routes.value.length === 0) {
    await routeStore.loadRoutes(0, 100) // Load more routes for selection
    routes.value = routeStore.routes
  }
}

const handleAirlineChange = async () => {
  form.aircraftId = undefined // Reset aircraft selection
  if (form.airlineId) {
    aircraft.value = await referenceStore.loadAircraftByAirline(form.airlineId)
  }
}

const disabledDate = (time: Date) => {
  // Disable past dates
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

// Watch for flight prop changes
watch(() => props.flight, (flight) => {
  if (flight) {
    // Convert datetime strings to time format for time pickers
    const schedDep = flight.scheduledDeparture ? new Date(`1970-01-01T${flight.scheduledDeparture.split('T')[1]}`) : ''
    const schedArr = flight.scheduledArrival ? new Date(`1970-01-01T${flight.scheduledArrival.split('T')[1]}`) : ''
    const actDep = flight.actualDeparture ? new Date(`1970-01-01T${flight.actualDeparture.split('T')[1]}`) : ''
    const actArr = flight.actualArrival ? new Date(`1970-01-01T${flight.actualArrival.split('T')[1]}`) : ''

    Object.assign(form, {
      flightNumber: flight.flightNumber,
      airlineId: flight.airline?.id || flight.airlineId, // Nested object varsa kullan
      aircraftId: flight.aircraft?.id || flight.aircraftId, // Nested object varsa kullan
      routeId: flight.route?.id, // Route artık nested object olarak geliyor
      flightDate: flight.flightDate,
      scheduledDeparture: schedDep,
      scheduledArrival: schedArr,
      actualDeparture: actDep,
      actualArrival: actArr,
      status: flight.status
    })

    // Load aircraft for the selected airline
    if (form.airlineId) {
      handleAirlineChange()
    }
  } else {
    // Reset form - değişiklik yok
    Object.assign(form, {
      flightNumber: '',
      airlineId: undefined,
      aircraftId: undefined,
      routeId: undefined,
      flightDate: '',
      scheduledDeparture: '',
      scheduledArrival: '',
      actualDeparture: '',
      actualArrival: '',
      status: 'SCHEDULED'
    })
  }
}, { immediate: true })

// Auto uppercase flight number
watch(() => form.flightNumber, (val) => {
  form.flightNumber = val.toUpperCase()
})

const validate = async () => {
  if (!formRef.value) return false

  try {
    await formRef.value.validate()

    // Proper datetime formatting
    const formatDateTime = (date: string, time: any) => {
      if (!date || !time) return undefined
      const timeStr = typeof time === 'string' ? time :
                     time instanceof Date ? time.toTimeString().slice(0, 5) :
                     ''
      return `${date}T${timeStr}:00`
    }

    const submitData: FlightRequest = {
      flightNumber: form.flightNumber,
      airlineId: form.airlineId!,
      aircraftId: form.aircraftId!,
      routeId: form.routeId!,
      scheduledDeparture: formatDateTime(form.flightDate, form.scheduledDeparture)!,
      scheduledArrival: formatDateTime(form.flightDate, form.scheduledArrival)!,
      actualDeparture: form.actualDeparture ? formatDateTime(form.flightDate, form.actualDeparture) : undefined,
      actualArrival: form.actualArrival ? formatDateTime(form.flightDate, form.actualArrival) : undefined,
      status: form.status,
      active: true
    }

    emit('submit', submitData)
    return true
  } catch {
    return false
  }
}

const formatTime = (timeValue: any) => {
  if (!timeValue) return ''
  if (typeof timeValue === 'string') return timeValue
  if (timeValue instanceof Date) {
    return timeValue.toTimeString().slice(0, 5)
  }
  return ''
}

onMounted(() => {
  loadAirlines()
  loadRoutes()
})

defineExpose({ validate })
</script>

<style scoped>
.route-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.route-name {
  font-weight: 500;
}

.route-path {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>