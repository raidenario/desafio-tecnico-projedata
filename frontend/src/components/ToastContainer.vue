<template>
    <div v-if="toasts.length > 0" class="toast-container">
        <div v-for="toast in toasts" :key="toast.id" :class="['toast', `toast-${toast.type}`]">
            <span>{{ toast.type === 'success' ? '✓' : toast.type === 'error' ? '✕' : 'ℹ' }}</span>
            <span>{{ toast.message }}</span>
        </div>
    </div>
</template>

<script setup>
defineProps({
    toasts: {
        type: Array,
        default: () => [],
    },
})
</script>
