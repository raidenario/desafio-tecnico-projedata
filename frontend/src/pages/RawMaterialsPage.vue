<template>
    <div v-if="loading" :style="{ padding: '20px' }">Carregando dados...</div>
    <div v-else class="page-wrapper">
        <div class="dashboard-header">Recurso Almoxarifado central</div>

        <div class="info-block">
            <div class="info-row">
                <div>
                    <span class="info-label">Setor</span>
                    <span class="info-value">101 - Insumos e Materiais Brutos</span>
                </div>
                <div class="info-actions">
                    <button class="btn btn-primary" @click="loadMaterials">Atualizar</button>
                    <button class="btn btn-success" @click="openCreate">+ Adicionar Novo</button>
                </div>
            </div>
        </div>

        <div class="kpi-row">
            <div class="kpi-card">
                <div class="kpi-card-header blue">Matérias-Primas Únicas</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container"><div class="kpi-value">{{ totalItems }}</div></div>
                    <div class="kpi-label">Itens Cadastrados</div>
                </div>
            </div>
            <div class="kpi-card">
                <div class="kpi-card-header blue">Com Estoque (+)</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container"><div class="kpi-value">{{ inStock }}</div></div>
                    <div class="kpi-label">Itens Disponíveis</div>
                </div>
            </div>
            <div class="kpi-card">
                <div class="kpi-card-header blue">Zerados/Falta</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container"><div class="kpi-value">{{ outOfStock }}</div></div>
                    <div class="kpi-label">Atenção Crítica</div>
                </div>
            </div>
            <div class="kpi-card" :style="{ borderColor: 'var(--green-status)' }">
                <div class="kpi-card-header green" :style="{ borderBottomColor: 'var(--green-status)' }">Nível de Abastecimento</div>
                <div class="kpi-card-body" :style="{ flexDirection: 'row', gap: '20px' }">
                    <div :style="{
                        width: '80px', height: '80px', borderRadius: '50%',
                        border: '6px solid var(--green-status)', borderTopColor: 'var(--border-color)',
                        display: 'flex', alignItems: 'center', justifyContent: 'center',
                        fontWeight: 900, fontSize: '1.2rem', color: 'var(--text-main)'
                    }">{{ statusOEE }}%</div>
                    <div :style="{ flex: 1, display: 'flex', flexDirection: 'column', gap: '8px' }">
                        <div :style="{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--border-color)', paddingBottom: '4px' }">
                            <span class="info-label">Críticos</span>
                            <span :style="{ fontWeight: 800 }">{{ lowStock }} Itens</span>
                        </div>
                        <div :style="{ display: 'flex', justifyContent: 'space-between' }">
                            <span class="info-label">OK</span>
                            <span :style="{ fontWeight: 800 }">{{ inStock - lowStock }} Itens</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="info-banner-grid">
            <div class="info-banner-item green">ATLET 75%</div>
            <div class="info-banner-item yellow">SUPRIMENTO 78%</div>
            <div class="info-banner-item red">PERDAS 97%</div>
            <div class="info-banner-item green" :style="{ backgroundColor: 'var(--green-dark)', color: 'white' }">OEE {{ statusOEE }}%</div>
        </div>

        <div class="table-panel">
            <div class="table-panel-header">Listagem de Lotes e Insumos Físicos</div>
            <div class="table-responsive">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th :style="{ width: '80px', textAlign: 'center' }">Código</th>
                            <th>Descrição do Insumo</th>
                            <th :style="{ textAlign: 'right' }">Qtd. Real (Mt/Un)</th>
                            <th :style="{ width: '120px', textAlign: 'center' }">Status</th>
                            <th :style="{ width: '150px', textAlign: 'center' }">Apontamento</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-if="materials.length === 0">
                            <td colspan="5" :style="{ textAlign: 'center', padding: '30px' }">Nenhum insumo encontrado.</td>
                        </tr>
                        <tr v-for="mat in materials" :key="mat.id">
                            <td :style="{ textAlign: 'center', fontWeight: 700, color: 'var(--blue-primary)' }">
                                {{ String(mat.id).padStart(5, '0') }}
                            </td>
                            <td :style="{ fontWeight: 700 }">{{ mat.name.toUpperCase() }}</td>
                            <td :style="{ textAlign: 'right', fontWeight: 900, fontSize: '1.05rem' }">
                                {{ formatNumber(mat.stockQuantity, 4) }}
                            </td>
                            <td :style="{ textAlign: 'center' }">
                                <span v-if="mat.stockQuantity <= 0" class="status-indicator status-error">Zerado</span>
                                <span v-else-if="mat.stockQuantity < 50" class="status-indicator status-warn">Baixo</span>
                                <span v-else class="status-indicator status-ok">Suficiente</span>
                            </td>
                            <td :style="{ textAlign: 'center' }">
                                <div class="btn-action-group" :style="{ justifyContent: 'center' }">
                                    <button class="btn btn-outline btn-sm" @click="openEdit(mat)">EDITAR</button>
                                    <button class="btn btn-danger btn-sm" @click="handleDelete(mat.id)">EXCLUIR</button>
                                </div>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Modal -->
        <div v-if="modalOpen" class="modal-overlay" @click="modalOpen = false">
            <div class="modal-content" @click.stop>
                <div class="modal-header">
                    <div class="modal-title">{{ editing ? 'APONTAMENTO DE EDIÇÃO' : 'CADASTRO DE NOVO INSUMO' }}</div>
                    <button class="modal-close-btn" @click="modalOpen = false">X</button>
                </div>
                <div class="modal-body">
                    <form @submit.prevent="handleSubmit">
                        <div class="form-group">
                            <label class="form-label">DESCRIÇÃO (NOME DA MATÉRIA)</label>
                            <input class="form-control" type="text" v-model="form.name" required autofocus :style="{ textTransform: 'uppercase' }" />
                        </div>
                        <div class="form-group">
                            <label class="form-label">SALDO REAL DE ESTOQUE</label>
                            <input class="form-control" type="number" step="0.0001" min="0" v-model="form.stockQuantity" required :style="{ fontWeight: 900, color: 'var(--blue-primary)', fontSize: '1.2rem' }" />
                        </div>
                        <div class="modal-actions">
                            <button type="button" class="btn btn-outline" @click="modalOpen = false">CANCELAR</button>
                            <button type="submit" class="btn btn-success" :disabled="saving">{{ saving ? 'PROCESSANDO...' : 'FINALIZAR APONTAMENTO' }}</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { rawMaterialApi } from '../api'
import { formatNumber } from '../utils/format'
import { useToast } from '../composables/useToast'

const toast = useToast()

const materials = ref([])
const loading = ref(true)
const modalOpen = ref(false)
const editing = ref(null)
const form = ref({ name: '', stockQuantity: '' })
const saving = ref(false)

const totalItems = computed(() => materials.value.length)
const inStock = computed(() => materials.value.filter(m => m.stockQuantity > 0).length)
const outOfStock = computed(() => totalItems.value - inStock.value)
const lowStock = computed(() => materials.value.filter(m => m.stockQuantity > 0 && m.stockQuantity < 50).length)
const statusOEE = computed(() => totalItems.value > 0 ? Math.round((inStock.value / totalItems.value) * 100) : 0)

async function loadMaterials() {
    try {
        const data = await rawMaterialApi.list()
        materials.value = data
    } catch (error) {
        toast.error('Erro ao carregar matérias-primas')
    } finally {
        loading.value = false
    }
}

function openCreate() {
    editing.value = null
    form.value = { name: '', stockQuantity: '' }
    modalOpen.value = true
}

function openEdit(material) {
    editing.value = material
    form.value = { name: material.name, stockQuantity: String(material.stockQuantity) }
    modalOpen.value = true
}

async function handleSubmit() {
    saving.value = true
    const payload = { name: form.value.name.trim(), stockQuantity: parseFloat(form.value.stockQuantity) }
    try {
        if (editing.value) {
            await rawMaterialApi.update(editing.value.id, payload)
            toast.success('Atualizado com sucesso')
        } else {
            await rawMaterialApi.create(payload)
            toast.success('Cadastrado com sucesso')
        }
        modalOpen.value = false
        loadMaterials()
    } catch (error) {
        toast.error(error.message)
    } finally {
        saving.value = false
    }
}

async function handleDelete(id) {
    if (!window.confirm('Deseja excluir esta matéria-prima?')) return
    try {
        await rawMaterialApi.delete(id)
        toast.success('Excluído')
        loadMaterials()
    } catch (error) {
        toast.error(error.message)
    }
}

onMounted(() => loadMaterials())
</script>
