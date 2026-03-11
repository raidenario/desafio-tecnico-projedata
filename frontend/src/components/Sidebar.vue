<template>
    <div v-if="isOpen" class="sidebar-overlay" @click="$emit('close')"></div>

    <aside :class="['sidebar', { open: isOpen }]">
        <div class="sidebar-brand">
            <div class="brand-text">Autoflex</div>
            <button class="close-sidebar-btn" @click="$emit('close')">✕</button>
        </div>

        <nav class="sidebar-nav">
            <router-link
                v-for="item in navItems"
                :key="item.path"
                :to="item.path"
                :class="['nav-item', { active: isActive(item.path) }]"
                @click="$emit('close')"
            >
                <span class="nav-icon">{{ item.initials }}</span>
                <span>{{ item.label }}</span>
            </router-link>
        </nav>

        <div class="sidebar-footer">
            <button class="theme-toggle" @click="$emit('toggle-dark-mode')">
                {{ darkMode ? 'Mudar para Claro' : 'Mudar para Escuro' }}
            </button>
            <div class="footer-date">{{ formattedDate }}</div>
            <div class="footer-time">{{ formattedTime }}</div>
        </div>
    </aside>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { format } from 'date-fns'
import { ptBR } from 'date-fns/locale'

defineProps({
    isOpen: Boolean,
    darkMode: Boolean,
})

defineEmits(['close', 'toggle-dark-mode'])

const route = useRoute()

const navItems = [
    { path: '/', label: 'Início', initials: 'IN' },
    { path: '/raw-materials', label: 'Apontamento (Matérias)', initials: 'AM' },
    { path: '/products', label: 'Setup (Produtos)', initials: 'SP' },
    { path: '/production', label: 'Fila (Produção)', initials: 'FP' },
]

const now = ref(new Date())
let timer = null

onMounted(() => {
    timer = setInterval(() => { now.value = new Date() }, 1000)
})

onUnmounted(() => {
    if (timer) clearInterval(timer)
})

const formattedDate = computed(() => format(now.value, "EEE, dd.MMM", { locale: ptBR }))
const formattedTime = computed(() => format(now.value, "HH:mm"))

function isActive(path) {
    if (path === '/') return route.path === '/'
    return route.path.startsWith(path)
}
</script>
