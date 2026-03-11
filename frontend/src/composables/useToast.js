import { ref, readonly } from 'vue'

const toasts = ref([])

function addToast(message, type = 'info') {
    const id = Date.now() + Math.random()
    toasts.value.push({ id, message, type })
    setTimeout(() => {
        toasts.value = toasts.value.filter(t => t.id !== id)
    }, 4000)
}

function success(msg) { addToast(msg, 'success') }
function error(msg) { addToast(msg, 'error') }
function info(msg) { addToast(msg, 'info') }

export function useToast() {
    return {
        toasts: readonly(toasts),
        success,
        error,
        info,
    }
}
