// src/utils/date.ts
export const formatDateTime = (dateString: string): string => {
    return new Date(dateString).toLocaleString('tr-TR', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    })
}

export const formatTime = (dateString: string): string => {
    return new Date(dateString).toLocaleTimeString('tr-TR', {
        hour: '2-digit',
        minute: '2-digit'
    })
}

export const formatDate = (dateString: string): string => {
    return new Date(dateString).toLocaleDateString('tr-TR')
}