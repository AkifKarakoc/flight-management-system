<template>
            <el-form
                ref="formRef"
                :model="form"
                :rules="rules"
                label-width="140px"
            >
              <!-- Route Name (auto-generated, readonly) -->
              <el-form-item label="Route Name">
                <el-input v-model="form.name" readonly placeholder="Auto-generated from airports" />
              </el-form-item>

              <!-- Route Description -->
              <el-form-item label="Description" prop="description">
                <el-input
                    v-model="form.description"
                    type="textarea"
                    :rows="2"
                    placeholder="Optional route description"
                />
              </el-form-item>

              <!-- Flight Type Selection -->
              <el-form-item label="Flight Type" prop="isDirectFlight">
                <el-radio-group v-model="form.isDirectFlight" @change="onFlightTypeChange">
                  <el-radio :label="true">Direct Flight</el-radio>
                  <el-radio :label="false">Connecting Flight</el-radio>
                </el-radio-group>
              </el-form-item>

              <!-- Origin Airport -->
              <el-form-item label="Origin Airport" prop="originAirportIata">
                <el-select
                    v-model="form.originAirportIata"
                    placeholder="Select origin airport"
                    filterable
                    remote
                    :remote-method="searchAirports"
                    @change="updateRouteName"
                    clearable
                >
                  <el-option
                      v-for="airport in airports"
                      :key="airport.iata"
                      :label="`${airport.iata} - ${airport.name} (${airport.city})`"
                      :value="airport.iata"
                  />
                </el-select>
              </el-form-item>

              <!-- Via Airports (only for connecting flights) -->
              <el-form-item
                  v-if="form.isDirectFlight === false"
                  label="Via Airports"
                  prop="viaAirportIatas"
              >
                <el-select
                    v-model="form.viaAirportIatas"
                    placeholder="Select via airports"
                    multiple
                    filterable
                    remote
                    :remote-method="searchAirports"
                    @change="updateRouteName"
                    clearable
                >
                  <el-option
                      v-for="airport in availableViaAirports"
                      :key="airport.iata"
                      :label="`${airport.iata} - ${airport.name} (${airport.city})`"
                      :value="airport.iata"
                  />
                </el-select>
                <div class="form-hint">Select intermediate airports in flight order</div>
              </el-form-item>

              <!-- Destination Airport -->
              <el-form-item label="Destination" prop="destinationAirportIata">
                <el-select
                    v-model="form.destinationAirportIata"
                    placeholder="Select destination airport"
                    filterable
                    remote
                    :remote-method="searchAirports"
                    @change="updateRouteName"
                    clearable
                >
                  <el-option
                      v-for="airport in availableDestinationAirports"
                      :key="airport.iata"
                      :label="`${airport.iata} - ${airport.name} (${airport.city})`"
                      :value="airport.iata"
                  />
                </el-select>
              </el-form-item>

              <!-- Estimated Duration -->
              <el-form-item label="Duration (min)" prop="estimatedDuration">
                <el-input-number
                    v-model="form.estimatedDuration"
                    :min="30"
                    :max="1440"
                    :step="15"
                />
                <span class="duration-hint">minutes</span>
              </el-form-item>

              <!-- Active Status -->
              <el-form-item label="Active">
                <el-switch v-model="form.active" />
              </el-form-item>
            </el-form>
          </template>

          <script setup lang="ts">
          import { ref, reactive, computed, watch } from 'vue'
          import type { FormInstance, FormRules } from 'element-plus'
          import type { Route, RouteRequest, Airport } from '@/types/api'
          import { useReferenceStore } from '@/stores/reference'

          interface Props {
            route?: Route | null
          }

          interface Emits {
            (e: 'submit', data: RouteRequest): void
          }

          const props = defineProps<Props>()
          const emit = defineEmits<Emits>()

          const formRef = ref<FormInstance>()
          const referenceStore = useReferenceStore()
          const airports = ref<Airport[]>([])

          const form = reactive({
            name: '',
            description: '',
            originAirportIata: '',
            destinationAirportIata: '',
            isDirectFlight: true,
            viaAirportIatas: [] as string[],
            estimatedDuration: 90,
            active: true
          })

          const rules: FormRules = {
            description: [
              { required: true, message: 'Description is required', trigger: 'blur' }
            ],
            originAirportIata: [
              { required: true, message: 'Origin airport is required', trigger: 'change' }
            ],
            destinationAirportIata: [
              { required: true, message: 'Destination airport is required', trigger: 'change' }
            ],
            isDirectFlight: [
              { required: true, message: 'Flight type is required', trigger: 'change' }
            ],
            viaAirportIatas: [
              {
                validator: (rule: any, value: string[], callback: Function) => {
                  if (form.isDirectFlight === false) {
                    if (!value || value.length === 0) {
                      callback(new Error('Please select at least one via airport'))
                    }
                  }
                  callback()
                },
                trigger: 'change'
              }
            ],
            estimatedDuration: [
              { required: true, message: 'Duration is required', trigger: 'blur' },
              { type: 'number', min: 30, max: 1440, message: 'Duration must be between 30 and 1440 minutes', trigger: 'blur' }
            ]
          }

          // Computed properties for filtered airports
          const availableViaAirports = computed(() => {
            return airports.value.filter(airport =>
                airport.iata !== form.originAirportIata &&
                airport.iata !== form.destinationAirportIata
            )
          })

          const availableDestinationAirports = computed(() => {
            return airports.value.filter(airport =>
                airport.iata !== form.originAirportIata &&
                !form.viaAirportIatas.includes(airport.iata)
            )
          })

          // Search airports
          const searchAirports = async (query: string) => {
            if (query && query.length >= 2) {
              try {
                airports.value = await referenceStore.searchAirports(query)
              } catch (error) {
                console.error('Failed to search airports:', error)
              }
            } else {
              // Load all airports if no query
              await referenceStore.loadAirports()
              airports.value = referenceStore.airports
            }
          }

          // Auto-generate route name
          const updateRouteName = () => {
            if (form.originAirportIata && form.destinationAirportIata) {
              const originAirport = airports.value.find(a => a.iata === form.originAirportIata)
              const destinationAirport = airports.value.find(a => a.iata === form.destinationAirportIata)

              if (originAirport && destinationAirport) {
                if (form.isDirectFlight) {
                  form.name = `${originAirport.city}-${destinationAirport.city} Direct`
                } else if (form.viaAirportIatas.length > 0) {
                  const viaNames = form.viaAirportIatas
                      .map(iata => airports.value.find(a => a.iata === iata)?.city)
                      .filter(Boolean)
                      .join('-')
                  form.name = `${originAirport.city}-${viaNames}-${destinationAirport.city}`
                } else {
                  form.name = `${originAirport.city}-${destinationAirport.city}`
                }
              }
            }
          }

          // Handle flight type change
          const onFlightTypeChange = () => {
            if (form.isDirectFlight === true) {
              form.viaAirportIatas = []
            }
            updateRouteName()
          }

          // Watch for route prop changes
          watch(() => props.route, async (route) => {
            console.log('Route prop changed:', route)

            if (route) {
              // Önce tüm airport'ları yükle
              await referenceStore.loadAirports()
              airports.value = [...referenceStore.airports]

              // Nested airport objelerinden IATA kodlarını al
              let originIata = ''
              let destinationIata = ''
              let viaIatas: string[] = []

              // Origin airport IATA'sını al
              if (route.originAirport && route.originAirport.iata) {
                originIata = route.originAirport.iata
              }

              // Destination airport IATA'sını al
              if (route.destinationAirport && route.destinationAirport.iata) {
                destinationIata = route.destinationAirport.iata
              }

              // Via airports IATA'larını al
              if (route.viaAirports && route.viaAirports.length > 0) {
                viaIatas = route.viaAirports
                  .map(airport => airport.iata)
                  .filter(Boolean) as string[]
              }

              // Form'u güncelle
              Object.assign(form, {
                name: route.name,
                description: route.description,
                originAirportIata: originIata,
                destinationAirportIata: destinationIata,
                viaAirportIatas: viaIatas,
                isDirectFlight: route.isDirectRoute || false,
                estimatedDuration: route.estimatedDuration || 90,
                active: route.active !== false
              })

              console.log('Form updated with airport IATAs:', {
                originAirportIata: form.originAirportIata,
                destinationAirportIata: form.destinationAirportIata,
                viaAirportIatas: form.viaAirportIatas
              })

              // Route name'i güncelle
              updateRouteName()
            } else {
              // Reset form
              Object.assign(form, {
                name: '',
                description: '',
                originAirportIata: '',
                destinationAirportIata: '',
                isDirectFlight: true,
                viaAirportIatas: [],
                estimatedDuration: 90,
                active: true
              })
            }
          }, { immediate: true })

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

          // Load initial airports
          referenceStore.loadAirports().then(() => {
            airports.value = referenceStore.airports
          })

          defineExpose({ validate })
          </script>

          <style scoped>
          .duration-hint {
            margin-left: 8px;
            color: var(--el-text-color-regular);
          }

          .form-hint {
            font-size: 12px;
            color: var(--el-text-color-placeholder);
            margin-top: 4px;
          }
          </style>