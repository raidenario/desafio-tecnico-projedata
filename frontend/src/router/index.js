import { createRouter, createWebHistory } from 'vue-router'
import DashboardPage from '../pages/DashboardPage.vue'
import ProductsPage from '../pages/ProductsPage.vue'
import RawMaterialsPage from '../pages/RawMaterialsPage.vue'
import ProductionPage from '../pages/ProductionPage.vue'

const routes = [
    { path: '/', component: DashboardPage },
    { path: '/products', component: ProductsPage },
    { path: '/raw-materials', component: RawMaterialsPage },
    { path: '/production', component: ProductionPage },
]

const router = createRouter({
    history: createWebHistory(),
    routes,
})

export default router
