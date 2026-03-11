<template>
    <div v-if="loading" :style="{ padding: '20px' }">Processando roteiro ótimo...</div>
    <div v-else class="page-wrapper">
        <div class="dashboard-header" :style="{ backgroundColor: 'var(--blue-primary)', color: 'white' }">
            Recurso Fila de Produção Otimizada
        </div>

        <div class="info-block">
            <div class="info-row">
                <div>
                    <span class="info-label">Operação</span>
                    <span class="info-value">301 - Simulador de Produção Máxima (Max Revenue)</span>
                </div>
                <div class="info-actions">
                    <button class="btn btn-success" @click="loadSuggestions">Recalcular MRP</button>
                </div>
            </div>
        </div>

        <div :style="{ backgroundColor: 'var(--bg-card)', padding: '12px', borderRadius: '4px', borderLeft: '4px solid var(--yellow-status)', color: 'var(--text-main)', border: '1px solid var(--border-color)', fontWeight: 500, fontSize: '0.85rem' }">
            <strong :style="{ fontWeight: 800 }">MENSAGEM DO MOTOR:</strong> O sistema prioriza os produtos com maior margem unitária. Ele simula o consumo da matéria prima alocando todo o estoque possível para o item mais caro e então desce a lista dos demais.
        </div>

        <div class="kpi-row">
            <div class="kpi-card">
                <div class="kpi-card-header green">Máquinas em Fila</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container"><div class="kpi-value">{{ productsToProduce }}</div></div>
                    <div class="kpi-label">Ordens de Produção (OP)</div>
                </div>
            </div>
            <div class="kpi-card">
                <div class="kpi-card-header blue">Total do Lote</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container"><div class="kpi-value">{{ formatNumber(totalUnits, 0) }}</div></div>
                    <div class="kpi-label">Peças Projetadas</div>
                </div>
            </div>
            <div class="kpi-card" :style="{ borderColor: 'var(--blue-primary)' }">
                <div class="kpi-card-header blue" :style="{ borderBottomColor: 'var(--blue-primary)' }">Linha Prioritária</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container">
                        <div class="kpi-value" :style="{ fontSize: '2rem' }">
                            {{ bestSellingItem ? String(bestSellingItem.productId).padStart(5, '0') : 'N/A' }}
                        </div>
                    </div>
                    <div class="kpi-label">{{ bestSellingItem ? 'Produto de Maior Rentabilidade' : 'Nenhuma Operação' }}</div>
                </div>
            </div>
            <div class="kpi-card" :style="{ borderColor: 'var(--green-status)' }">
                <div class="kpi-card-header green" :style="{ borderBottomColor: 'var(--green-status)' }">VGV Total Apurado (R$)</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container">
                        <div class="kpi-value" :style="{ fontSize: '2.4rem' }">
                            {{ formatCurrency(data.totalValue).replace('R$', '').trim() }}
                        </div>
                    </div>
                    <div class="kpi-label">Faturamento Máximo</div>
                </div>
            </div>
        </div>

        <div class="info-banner-grid">
            <div class="info-banner-item green">CAPACIDADE 100%</div>
            <div class="info-banner-item green">OP. NORMAL</div>
            <div class="info-banner-item blue">OEE MÁXIMO</div>
        </div>

        <div class="table-panel">
            <div class="table-panel-header">Mestre de Produção (Lista Recomendada)</div>
            <div class="table-responsive">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th :style="{ width: '80px', textAlign: 'center' }">Ref OP</th>
                            <th>Descrição do Lote Final</th>
                            <th :style="{ textAlign: 'right', width: '120px' }">Preço UN</th>
                            <th :style="{ textAlign: 'right', width: '150px' }">Qtd. Produzir</th>
                            <th :style="{ textAlign: 'right', width: '200px' }">Subtotal Gerado</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-if="!producesAnything">
                            <td colspan="5" :style="{ textAlign: 'center', padding: '40px', color: 'var(--red-status)', fontWeight: 700 }">
                                ESTOQUE INSUFICIENTE. Não é possível gerar ordem de produção para nenhum produto com a matéria-prima atual.
                            </td>
                        </tr>
                        <tr v-for="(item, idx) in data.items" :key="item.productId" :style="{ backgroundColor: idx === 0 ? 'rgba(52, 211, 81, 0.1)' : 'transparent' }">
                            <td :style="{ textAlign: 'center', fontWeight: 900, color: 'var(--blue-primary)', backgroundColor: 'var(--bg-page)' }">
                                {{ item.productId }}00{{ idx + 1 }}
                            </td>
                            <td :style="{ fontWeight: 800 }">
                                {{ item.productName.toUpperCase() }}
                                <span v-if="idx === 0" :style="{ marginLeft: '8px', padding: '2px 6px', backgroundColor: 'var(--green-status)', color: '#111', borderRadius: '4px', fontSize: '0.7rem' }">PRIORIDADE ALTA</span>
                            </td>
                            <td :style="{ textAlign: 'right', fontWeight: 500 }">{{ formatCurrency(item.productValue) }}</td>
                            <td :style="{ textAlign: 'right', fontWeight: 900, color: 'var(--blue-primary)', fontSize: '1.2rem' }">
                                {{ formatNumber(item.quantity, 0) }} UN
                            </td>
                            <td :style="{ textAlign: 'right', fontWeight: 900, color: 'var(--green-status)', fontSize: '1.1rem' }">
                                {{ formatCurrency(item.totalValue) }}
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { productionApi, rawMaterialApi } from '../api'
import { formatCurrency, formatNumber } from '../utils/format'
import { useToast } from '../composables/useToast'

const toast = useToast()

const data = ref({ items: [], totalValue: 0, initialStock: [] })
const loading = ref(true)

const producesAnything = computed(() => data.value.items.length > 0)
const productsToProduce = computed(() => producesAnything.value ? data.value.items.length : 0)
const totalUnits = computed(() => producesAnything.value ? data.value.items.reduce((sum, item) => sum + item.quantity, 0) : 0)
const bestSellingItem = computed(() => producesAnything.value ? data.value.items.reduce((prev, current) => (prev.productValue > current.productValue) ? prev : current) : null)

async function loadSuggestions() {
    loading.value = true
    try {
        const [suggestions, stock] = await Promise.all([
            productionApi.getSuggestions(),
            rawMaterialApi.list()
        ])
        data.value = { ...suggestions, initialStock: stock }
    } catch (error) {
        toast.error('Erro ao calcular fila de produção')
    } finally {
        loading.value = false
    }
}

onMounted(() => loadSuggestions())
</script>
