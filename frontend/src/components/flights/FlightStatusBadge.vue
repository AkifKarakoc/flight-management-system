<template>
  <el-tag :type="tagType" :size="size" :effect="effect">
    <el-icon v-if="showIcon" class="status-icon">
      <component :is="statusIcon" />
    </el-icon>
    {{ formatStatus(status) }}
  </el-tag>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import {
  Clock,
  Warning,
  Promotion,
  SuccessFilled,
  CircleClose
} from '@element-plus/icons-vue'

interface Props {
  status: string
  size?: 'large' | 'default' | 'small'
  effect?: 'dark' | 'light' | 'plain'
  showIcon?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  size: 'small',
  effect: 'light',
  showIcon: false
})

const tagType = computed(() => {
  switch (props.status) {
    case 'SCHEDULED': return ''
    case 'DELAYED': return 'warning'
    case 'DEPARTED': return 'primary'
    case 'EN_ROUTE': return 'primary'
    case 'ARRIVED': return 'success'
    case 'CANCELLED': return 'danger'
    default: return 'info'
  }
})

const statusIcon = computed(() => {
  switch (props.status) {
    case 'SCHEDULED': return Clock
    case 'DELAYED': return Warning
    case 'DEPARTED': return Promotion
    case 'EN_ROUTE': return Promotion
    case 'ARRIVED': return SuccessFilled
    case 'CANCELLED': return CircleClose
    default: return Clock
  }
})

const formatStatus = (status: string): string => {
  switch (status) {
    case 'EN_ROUTE': return 'En Route'
    default: return status.charAt(0) + status.slice(1).toLowerCase()
  }
}
</script>

<style scoped>
.status-icon {
  margin-right: 4px;
}
</style>