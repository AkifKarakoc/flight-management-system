// src/composables/usePagination.ts
import { ref, computed } from 'vue'

export function usePagination(initialSize = 20) {
    const currentPage = ref(1) // Element Plus uses 1-based pagination
    const pageSize = ref(initialSize)
    const total = ref(0)

    const offset = computed(() => (currentPage.value - 1) * pageSize.value)

    const handlePageChange = (page: number) => {
        currentPage.value = page
    }

    const handleSizeChange = (size: number) => {
        pageSize.value = size
        currentPage.value = 1
    }

    const reset = () => {
        currentPage.value = 1
        total.value = 0
    }

    return {
        currentPage,
        pageSize,
        total,
        offset,
        handlePageChange,
        handleSizeChange,
        reset
    }
}