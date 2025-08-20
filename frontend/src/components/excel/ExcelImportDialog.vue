<template>
  <el-dialog
      v-model="visible"
      title="Import Flights from Excel"
      width="600px"
      :close-on-click-modal="false"
      @close="handleClose"
  >
    <div class="import-dialog-content">
      <!-- Upload Section -->
      <div v-if="!showResults" class="upload-section">
        <ExcelUpload
            ref="uploadRef"
            :uploading="importing"
            :downloading-template="downloadingTemplate"
            @upload="handleUpload"
            @download-template="handleDownloadTemplate"
        />
      </div>

      <!-- Results Section -->
      <div v-if="showResults && importResults" class="results-section">
        <ImportResults
            :results="importResults"
            @close="handleClose"
            @refresh="handleRefresh"
        />
      </div>

      <!-- Help Section -->
      <div v-if="!showResults" class="help-section">
        <el-collapse v-model="activeHelp">
          <el-collapse-item name="format" title="Excel Format Guidelines">
            <div class="help-content">
              <h4>Required Columns:</h4>
              <ul>
                <li><strong>FlightNumber:</strong> Airline code + number (e.g., TK001)</li>
                <li><strong>Airline:</strong> IATA code (e.g., TK)</li>
                <li><strong>Aircraft:</strong> Registration number (e.g., TC-JRO)</li>
                <li><strong>Origin:</strong> Origin airport IATA code (e.g., IST)</li>
                <li><strong>Destination:</strong> Destination airport IATA code (e.g., ADB)</li>
                <li><strong>DateTime:</strong> Flight date (YYYY-MM-DD)</li>
                <li><strong>STD:</strong> Scheduled departure time (HH:MM)</li>
                <li><strong>STA:</strong> Scheduled arrival time (HH:MM)</li>
              </ul>

              <h4>Optional Columns:</h4>
              <ul>
                <li><strong>ViaStations:</strong> Via airport IATA codes, comma-separated</li>
                <li><strong>Status:</strong> Flight status (default: SCHEDULED)</li>
              </ul>
            </div>
          </el-collapse-item>

          <el-collapse-item name="tips" title="Import Tips">
            <div class="help-content">
              <el-alert
                  title="Important Notes"
                  type="info"
                  :closable="false"
                  show-icon
              >
                <ul>
                  <li>Ensure all referenced airlines and aircraft exist in the system</li>
                  <li>Airport codes must be valid IATA codes</li>
                  <li>Flight numbers must be unique for each date</li>
                  <li>Times should be in 24-hour format (HH:MM)</li>
                  <li>Maximum file size: 10MB</li>
                </ul>
              </el-alert>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
    </div>

    <template #footer v-if="!showResults">
      <div class="dialog-footer">
        <el-button @click="handleClose">Cancel</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useExcelImport } from '@/composables/useExcelImport'
import ExcelUpload from '@/components/excel/ExcelUpload.vue'
import ImportResults from '@/components/excel/ImportResults.vue'

interface Props {
  modelValue: boolean
}

interface Emits {
  (e: 'update:modelValue', value: boolean): void
  (e: 'imported'): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const uploadRef = ref()
const activeHelp = ref(['format'])

const {
  importing,
  downloadingTemplate,
  importResults,
  downloadTemplate,
  importFlights,
  resetResults
} = useExcelImport()

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const showResults = computed(() => !!importResults.value)

const handleUpload = async (file: File) => {
  const result = await importFlights(file)
  if (result && result.successCount > 0) {
    emit('imported')
  }
}

const handleDownloadTemplate = async () => {
  await downloadTemplate()
}

const handleClose = () => {
  visible.value = false
  resetResults()
  if (uploadRef.value) {
    uploadRef.value.resetUpload()
  }
}

const handleRefresh = () => {
  handleClose()
  emit('imported')
}
</script>

<style scoped>
.import-dialog-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.help-section {
  margin-top: 20px;
}

.help-content h4 {
  margin: 0 0 8px 0;
  color: var(--el-text-color-primary);
  font-size: 14px;
}

.help-content ul {
  margin: 0;
  padding-left: 20px;
}

.help-content li {
  margin-bottom: 4px;
  font-size: 13px;
  line-height: 1.4;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}

:deep(.el-collapse-item__header) {
  font-weight: 500;
}

:deep(.el-alert ul) {
  margin: 8px 0;
}

:deep(.el-alert li) {
  margin-bottom: 4px;
}
</style>