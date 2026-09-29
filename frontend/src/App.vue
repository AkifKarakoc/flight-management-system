<template>
  <ErrorBoundary>
    <div id="app">
      <router-view v-if="$route.meta.requiresGuest" />
      <BaseLayout v-else />
    </div>
  </ErrorBoundary>
</template>

<script setup lang="ts">
import BaseLayout from '@/components/BaseLayout.vue'
import ErrorBoundary from '@/components/common/ErrorBoundary.vue'
</script>

<style>
#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}

html, body {
  margin: 0;
  padding: 0;
  height: 100%;
}
</style>
