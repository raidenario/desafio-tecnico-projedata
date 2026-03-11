<template>
    <div class="app-container">
        <Sidebar
            :isOpen="sidebarOpen"
            :darkMode="darkMode"
            @close="sidebarOpen = false"
            @toggle-dark-mode="toggleDarkMode"
        />

        <main class="main-content">
            <div class="mobile-header">
                <button class="menu-btn" @click="sidebarOpen = true">
                    <svg width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <line x1="3" y1="12" x2="21" y2="12"></line>
                        <line x1="3" y1="6" x2="21" y2="6"></line>
                        <line x1="3" y1="18" x2="21" y2="18"></line>
                    </svg>
                </button>
                <div class="brand-text">Autoflex</div>
            </div>

            <router-view />
        </main>

        <ToastContainer :toasts="toast.toasts.value" />
    </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import Sidebar from './components/Sidebar.vue'
import ToastContainer from './components/ToastContainer.vue'
import { useToast } from './composables/useToast'

const toast = useToast()
const sidebarOpen = ref(false)
const darkMode = ref(localStorage.getItem('theme') === 'dark')

function toggleDarkMode() {
    darkMode.value = !darkMode.value
}

function applyTheme(isDark) {
    if (isDark) {
        document.documentElement.setAttribute('data-theme', 'dark')
        localStorage.setItem('theme', 'dark')
    } else {
        document.documentElement.removeAttribute('data-theme')
        localStorage.setItem('theme', 'light')
    }
}

watch(darkMode, (val) => applyTheme(val))
onMounted(() => applyTheme(darkMode.value))
</script>
