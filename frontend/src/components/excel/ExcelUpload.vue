<template>
  <div class="excel-upload">
    <el-upload
        ref="uploadRef"
        class="upload-area"
        drag
        :auto-upload="false"
        :show-file-list="false"
        :accept="acceptedTypes"
        :on-change="handleFileChange"
        :on-exceed="handleExceed"
        :limit="1"
    >
      <div class="upload-content">
        <el-icon class="upload-icon" :size="48">
          <UploadFilled />
        </el-icon>
        <div class="upload-text">
          <p class="upload-title">Click or drag Excel file here</p>
          <p class="upload-subtitle">Support .xlsx and .xls files (max 10MB)</p>
        </div>
      </div>
    </el-upload>

    <!-- File Info -->
    <div v-if="selectedFile" class="file-info">
      <el-card shadow="hover">
        <div class="file-details">
          <div class="file-icon">
            <el-icon :size="32" color="#67c23a">
              <Document />
            </el-icon>
          </div>
          <div class="file-data">
            <h4>{{ fileInfo.name }}</h4>
            <p>Size: {{ fileInfo.size }} | Modified: {{ fileInfo.lastModified }}</p>
          </div>
          <div class="file-actions">
            <el-button @click="clearFile" size="small" plain>
              <el-icon><Close /></el-icon>
              Remove
            </el-button>
          </div>
        </div>
      </el-card>
    </div>

    <!-- Action Buttons -->
    <div class="upload-actions" v-if="selectedFile">
      <el-button
          type="primary"
          :loading="uploading"
          @click="handleUpload"
          size="large"
      >
        <el-icon><Upload /></el-icon>
        {{ uploading ? 'Importing...' : 'Import Flights' }}
      </el-button>
    </div>

    <!-- Template Download -->
    <div class="template-section">
      <el-divider content-position="center">Need a template?</el-divider>
      <el-button
          @click="downloadTemplate"
          :loading="downloadingTemplate"
          plain
      >
        <el-icon><Download /></el-icon>
        Download Excel Template
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  UploadFilled,
  Document,
  Close,
  Upload,
  Download
} from '@element-plus/icons-vue'
import type { UploadInstance, UploadFile } from 'element-plus'
import { getFileInfo, validateExcelFile } from '@/utils/excel'

interface Props {
  uploading?: boolean
  downloadingTemplate?: boolean
}

interface Emits {
  (e: 'upload', file: File): void
  (e: 'download-template'): void
}

const props = withDefaults(defineProps<Props>(), {
  uploading: false,
  downloadingTemplate: false
})

const emit = defineEmits<Emits>()

const uploadRef = ref<UploadInstance>()
const selectedFile = ref<File | null>(null)

const acceptedTypes = '.xlsx,.xls,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,application/vnd.ms-excel'

const fileInfo = computed(() => {
  if (!selectedFile.value) return null
  return getFileInfo(selectedFile.value)
})

const handleFileChange = (uploadFile: UploadFile) => {
  const file = uploadFile.raw
  if (!file) return

  // Validate file
  const validation = validateExcelFile(file)
  if (!validation.valid) {
    ElMessage.error(validation.error!)
    return
  }

  selectedFile.value = file
  ElMessage.success('File selected successfully')
}

const handleExceed = () => {
  ElMessage.warning('You can only upload one file at a time')
}

const clearFile = () => {
  selectedFile.value = null
  uploadRef.value?.clearFiles()
}

const handleUpload = () => {
  if (!selectedFile.value) {
    ElMessage.warning('Please select a file first')
    return
  }

  emit('upload', selectedFile.value)
}

const downloadTemplate = () => {
  emit('download-template')
}

// Reset file when upload completes
const resetUpload = () => {
  clearFile()
}

defineExpose({ resetUpload })
</script>

<style scoped>
.excel-upload {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.upload-area {
  width: 100%;
}

.upload-area :deep(.el-upload) {
  width: 100%;
}

.upload-area :deep(.el-upload-dragger) {
  width: 100%;
  height: 180px;
  border: 2px dashed var(--el-border-color);
  border-radius: 6px;
  background: var(--el-bg-color-page);
  transition: all 0.3s;
}

.upload-area :deep(.el-upload-dragger:hover) {
  border-color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}

.upload-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  gap: 16px;
}

.upload-icon {
  color: var(--el-text-color-secondary);
}

.upload-text {
  text-align: center;
}

.upload-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.upload-subtitle {
  margin: 0;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.file-info {
  margin: 20px 0;
}

.file-details {
  display: flex;
  align-items: center;
  gap: 16px;
}

.file-data {
  flex: 1;
}

.file-data h4 {
  margin: 0 0 4px 0;
  color: var(--el-text-color-primary);
  font-size: 14px;
}

.file-data p {
  margin: 0;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.upload-actions {
  display: flex;
  justify-content: center;
}

.template-section {
  text-align: center;
  padding-top: 20px;
}
</style>