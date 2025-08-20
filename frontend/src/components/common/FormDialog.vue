<template>
  <el-dialog
      :model-value="visible"
      :title="title"
      :width="width"
      :close-on-click-modal="false"
      @close="$emit('close')"
  >
    <slot />

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="$emit('close')">Cancel</el-button>
        <el-button
            type="primary"
            :loading="loading"
            @click="$emit('submit')"
        >
          {{ submitText }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
interface Props {
  visible: boolean
  title: string
  loading?: boolean
  submitText?: string
  width?: string
}

interface Emits {
  (e: 'close'): void
  (e: 'submit'): void
}

withDefaults(defineProps<Props>(), {
  loading: false,
  submitText: 'Save',
  width: '500px'
})

defineEmits<Emits>()
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>