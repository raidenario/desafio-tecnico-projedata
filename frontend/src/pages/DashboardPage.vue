<template>
    <div class="page-wrapper">
        <div class="dashboard-header">
            Painel Principal de Gestão
        </div>

        <div v-if="notifications.length > 0" :style="{ backgroundColor: '#fee2e2', border: '1px solid #f87171', color: '#991b1b', padding: '16px', borderRadius: '4px' }">
            <h4 :style="{ marginBottom: '8px', fontWeight: '900' }">ATENÇÃO: ESTOQUE CRÍTICO</h4>
            <ul :style="{ paddingLeft: '20px', listStyleType: 'disc' }">
                <li v-for="n in notifications" :key="n.rawMaterialId" :style="{ marginBottom: '4px' }">
                    <strong>{{ n.rawMaterialName }}</strong> (Quantidade: {{ n.currentStock }}) - Risco para: {{ n.affectedProducts.join(', ') }}
                </li>
            </ul>
        </div>

        <div class="info-block">
            <div class="info-row">
                <div>
                    <span class="info-label">Módulo</span>
                    <span class="info-value">001 - Visão Estratégica Geral</span>
                </div>
                <div class="info-actions">
                    <button class="btn btn-primary" @click="loadData">Atualizar Indicadores</button>
                </div>
            </div>
        </div>

        <div class="kpi-row">
            <div class="kpi-card">
                <div class="kpi-card-header blue">Mix de Produtos</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container">
                        <div class="kpi-value">{{ stats.products }}</div>
                    </div>
                    <div class="kpi-label">Produtos Cadastrados</div>
                </div>
            </div>

            <div class="kpi-card">
                <div class="kpi-card-header blue">Base de Insumos</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container">
                        <div class="kpi-value">{{ stats.rawMaterials }}</div>
                    </div>
                    <div class="kpi-label">Matérias-Primas Únicas</div>
                </div>
            </div>

            <div class="kpi-card">
                <div class="kpi-card-header green">Capacidade Imediata</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container">
                        <div class="kpi-value">{{ stats.suggestedItems }}</div>
                    </div>
                    <div class="kpi-label">Unidades Produzíveis</div>
                </div>
            </div>

            <div class="kpi-card" :style="{ borderColor: 'var(--green-dark)' }">
                <div class="kpi-card-header green" :style="{ borderBottomColor: 'var(--green-dark)' }">
                    Receita Potencial (R$)
                </div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container">
                        <div class="kpi-value" :style="{ fontSize: '2rem', marginTop: '10px' }">
                            {{ stats.totalValue.toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) }}
                        </div>
                    </div>
                    <div class="kpi-label">Baseado no Estoque Atual</div>
                </div>
            </div>
        </div>

        <div class="info-banner-grid">
            <div class="info-banner-item green">OPERAÇÃO ATIVA 100%</div>
            <div class="info-banner-item yellow">ATENÇÃO AO SUPRIMENTO</div>
            <div class="info-banner-item blue">EFICIÊNCIA OEE ALTA</div>
        </div>

        <div class="table-panel">
            <div class="table-panel-header">Instruções de Operação Diária</div>
            <div :style="{ padding: 'var(--space-6)', backgroundColor: 'var(--bg-page)' }">
                <div :style="{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)' }">
                    <div :style="{ display: 'flex', gap: '16px', alignItems: 'flex-start' }">
                        <div :style="{ backgroundColor: 'var(--blue-primary)', color: 'white', padding: '4px 12px', fontWeight: 900, borderRadius: '4px' }">01</div>
                        <div>
                            <h3 :style="{ color: 'var(--blue-primary)', marginBottom: '4px' }">APONTAMENTO DE MATÉRIAS-PRIMAS</h3>
                            <p :style="{ color: 'var(--text-muted)' }">Acesse o menu de Apontamento para registrar o saldo real de estoque, controlando perdas e consumo atual.</p>
                        </div>
                    </div>

                    <div :style="{ display: 'flex', gap: '16px', alignItems: 'flex-start' }">
                        <div :style="{ backgroundColor: 'var(--blue-primary)', color: 'white', padding: '4px 12px', fontWeight: 900, borderRadius: '4px' }">02</div>
                        <div>
                            <h3 :style="{ color: 'var(--blue-primary)', marginBottom: '4px' }">SETUP DE PRODUTOS</h3>
                            <p :style="{ color: 'var(--text-muted)' }">Configure os produtos finais e relacione a engenharia do produto (quais matérias-primas e quantas unidades cada produto consome).</p>
                        </div>
                    </div>

                    <div :style="{ display: 'flex', gap: '16px', alignItems: 'flex-start' }">
                        <div :style="{ backgroundColor: 'var(--green-status)', color: '#111', padding: '4px 12px', fontWeight: 900, borderRadius: '4px' }">03</div>
                        <div>
                            <h3 :style="{ color: 'var(--blue-primary)', marginBottom: '4px' }">FILA DE PRODUÇÃO (SUGESTÃO)</h3>
                            <p :style="{ color: 'var(--text-muted)' }">Utilize o motor de cálculo inteligente que cruza o saldo do almoxarifado com a engenharia dos produtos, sugerindo a fila mais lucrativa possível.</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productApi, rawMaterialApi, productionApi, notificationApi } from '../api'

const stats = ref({ products: 0, rawMaterials: 0, suggestedItems: 0, totalValue: 0 })
const notifications = ref([])
const loading = ref(true)

async function loadData() {
    loading.value = true
    try {
        const [products, rawMaterials, suggestions, notifs] = await Promise.all([
            productApi.list(),
            rawMaterialApi.list(),
            productionApi.getSuggestions().catch(() => ({ items: [], totalValue: 0 })),
            notificationApi.getLowStock().catch(() => [])
        ])

        stats.value = {
            products: products.length,
            rawMaterials: rawMaterials.length,
            suggestedItems: suggestions.items ? suggestions.items.reduce((sum, i) => sum + i.quantity, 0) : 0,
            totalValue: suggestions.totalValue || 0,
        }
        notifications.value = notifs
    } catch (error) {
        console.error('Falha ao carregar dados:', error)
    } finally {
        loading.value = false
    }
}

onMounted(() => loadData())
</script>
