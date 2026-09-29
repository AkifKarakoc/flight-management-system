import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import { ElMessage } from 'element-plus'
import 'element-plus/dist/index.css'
import './assets/main.css'
import App from './App.vue'
import router from './router'
import { permission } from './directives/permission'

const app = createApp(App)

app.use(createPinia())
app.use(ElementPlus)
app.use(router)

app.directive('permission', permission)

// Global error handling for uncaught component errors
app.config.errorHandler = (err, _instance, info) => {
    console.error('Global error handler:', err, info)
    ElMessage.error('An unexpected error occurred')
}

// Global error handling for uncaught runtime errors
window.addEventListener('error', (event) => {
    console.error('Uncaught error:', event.error || event.message)
})

// Global error handling for unhandled promise rejections
window.addEventListener('unhandledrejection', (event) => {
    console.error('Unhandled promise rejection:', event.reason)
    ElMessage.error('An unexpected error occurred')
})

app.mount('#app')
