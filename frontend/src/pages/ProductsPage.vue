<template>
    <div v-if="loading" :style="{ padding: '20px' }">Carregando dados...</div>
    <div v-else class="page-wrapper">
        <div class="dashboard-header">Recurso Engenharia de Produtos</div>

        <div class="info-block">
            <div class="info-row">
                <div>
                    <span class="info-label">Setor</span>
                    <span class="info-value">201 - Cadastramento e Estrutura de Produto</span>
                </div>
                <div class="info-actions">
                    <button class="btn btn-primary" @click="loadData">Atualizar</button>
                    <button class="btn btn-success" @click="openCreateProduct">+ Adicionar Referência</button>
                </div>
            </div>
        </div>

        <div class="kpi-row">
            <div class="kpi-card">
                <div class="kpi-card-header blue">Referências Ativas</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container"><div class="kpi-value">{{ totalProducts }}</div></div>
                    <div class="kpi-label">Produtos Totais</div>
                </div>
            </div>
            <div class="kpi-card">
                <div class="kpi-card-header blue">Composição OK</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container"><div class="kpi-value">{{ productsWithComposition }}</div></div>
                    <div class="kpi-label">Aptos para Produção</div>
                </div>
            </div>
            <div class="kpi-card">
                <div class="kpi-card-header red">Cadastro Incompleto</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container"><div class="kpi-value">{{ productsWithoutComposition }}</div></div>
                    <div class="kpi-label" :style="{ color: 'var(--red-status)' }">Sem Matéria-Prima</div>
                </div>
            </div>
            <div class="kpi-card" :style="{ borderColor: 'var(--green-status)' }">
                <div class="kpi-card-header green" :style="{ borderBottomColor: 'var(--green-status)' }">Maior Valor Agregado</div>
                <div class="kpi-card-body">
                    <div class="kpi-value-container">
                        <div class="kpi-value" :style="{ fontSize: '2.4rem' }">
                            <span :style="{ fontSize: '1rem', color: '#666' }">R$</span>{{ formatNumber(highestValueProduct, 2) }}
                        </div>
                    </div>
                    <div class="kpi-label">Referência Mais Cara</div>
                </div>
            </div>
        </div>

        <div class="info-banner-grid">
            <div class="info-banner-item green">APROVAÇÃO 92%</div>
            <div class="info-banner-item blue">ENGENHARIA 100%</div>
            <div class="info-banner-item yellow">ATUALIZAÇÕES PENDENTES</div>
        </div>

        <div class="table-panel">
            <div class="table-panel-header">Listagem Mestra de Produtos (BOM)</div>
            <div class="table-responsive">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th :style="{ width: '80px', textAlign: 'center' }">Ref</th>
                            <th>Descrição do Produto Final</th>
                            <th :style="{ textAlign: 'right', width: '150px' }">Valor de Tabela</th>
                            <th :style="{ width: '120px', textAlign: 'center' }">Status</th>
                            <th :style="{ width: '220px', textAlign: 'center' }">Ações / Apontamento</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-if="products.length === 0">
                            <td colspan="5" :style="{ textAlign: 'center', padding: '30px' }">Nenhum produto encontrado.</td>
                        </tr>
                        <template v-for="prod in products" :key="prod.id">
                            <tr>
                                <td :style="{ textAlign: 'center', fontWeight: 700, color: 'var(--blue-primary)' }">
                                    {{ String(prod.id).padStart(5, '0') }}
                                </td>
                                <td :style="{ fontWeight: 700 }">{{ prod.name.toUpperCase() }}</td>
                                <td :style="{ textAlign: 'right', fontWeight: 900, fontSize: '1.05rem', color: 'var(--green-status)' }">
                                    {{ formatCurrency(prod.value) }}
                                </td>
                                <td :style="{ textAlign: 'center' }">
                                    <span v-if="prod.rawMaterials?.length > 0" class="status-indicator status-ok">COM BOM</span>
                                    <span v-else class="status-indicator status-warn">BOM VAZIA</span>
                                </td>
                                <td :style="{ textAlign: 'center' }">
                                    <div class="btn-action-group" :style="{ justifyContent: 'center' }">
                                        <button class="btn btn-outline btn-sm" @click="expandedId = expandedId === prod.id ? null : prod.id">
                                            {{ expandedId === prod.id ? 'OCULTAR BOM' : 'VER BOM' }}
                                        </button>
                                        <button class="btn btn-primary btn-sm" @click="openEditProduct(prod)">EDITAR</button>
                                        <button class="btn btn-danger btn-sm" @click="handleDeleteProduct(prod.id)">EXCLUIR</button>
                                    </div>
                                </td>
                            </tr>

                            <tr v-if="expandedId === prod.id">
                                <td colspan="5" :style="{ padding: 0, border: 'none' }">
                                    <div :style="{ padding: 'var(--space-4)', backgroundColor: 'var(--bg-card)', borderBottom: '1px solid var(--border-color)', borderLeft: '4px solid var(--blue-primary)' }">
                                        <div :style="{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '12px' }">
                                            <h4 :style="{ color: 'var(--text-main)', fontSize: '0.85rem' }">ESTRUTURA DE PRODUTO (BOM) PARA: {{ prod.name.toUpperCase() }}</h4>
                                            <button class="btn btn-success btn-sm" @click="openAddMaterial(prod)">+ ADICIONAR INSUMO</button>
                                        </div>

                                        <div v-if="(prod.rawMaterials || []).length === 0" :style="{ color: 'var(--red-status)', fontWeight: 700, fontSize: '0.85rem' }">
                                            Nenhuma matéria-prima (insumo) associada. Este produto não pode ser fabricado.
                                        </div>
                                        <table v-else class="data-table" :style="{ backgroundColor: 'var(--bg-page)' }">
                                            <thead>
                                                <tr>
                                                    <th>Insumo</th>
                                                    <th :style="{ textAlign: 'right' }">Qtd. Únitária Necessária</th>
                                                    <th :style="{ width: '80px', textAlign: 'center' }">Ação</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <tr v-for="rm in prod.rawMaterials" :key="rm.id">
                                                    <td :style="{ fontWeight: 700 }">{{ rm.rawMaterialName.toUpperCase() }}</td>
                                                    <td :style="{ textAlign: 'right', fontWeight: 900, color: 'var(--blue-primary)' }">{{ formatNumber(rm.quantity, 4) }} MT/UN</td>
                                                    <td :style="{ textAlign: 'center' }">
                                                        <button class="btn btn-danger btn-sm" @click="handleRemoveMaterial(prod.id, rm.id)">Remover</button>
                                                    </td>
                                                </tr>
                                            </tbody>
                                        </table>
                                    </div>
                                </td>
                            </tr>
                        </template>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Product Modal -->
        <div v-if="productModalOpen" class="modal-overlay" @click="productModalOpen = false">
            <div class="modal-content" @click.stop :style="{ maxWidth: '640px' }">
                <div class="modal-header">
                    <div class="modal-title">{{ editingProduct ? 'APONTAMENTO DE EDIÇÃO (PRODUTO)' : 'CADASTRO DE NOVA REFERÊNCIA' }}</div>
                    <button class="modal-close-btn" @click="productModalOpen = false">X</button>
                </div>
                <div class="modal-body">
                    <form @submit.prevent="handleProductSubmit">
                        <div class="form-group">
                            <label class="form-label">DESCRIÇÃO DO PRODUTO FINAL</label>
                            <input class="form-control" type="text" v-model="productForm.name" required autofocus :style="{ textTransform: 'uppercase' }" />
                        </div>
                        <div class="form-group">
                            <label class="form-label">VALOR DE MERCADO (R$)</label>
                            <input class="form-control" type="number" step="0.01" min="0" v-model="productForm.value" required :style="{ fontWeight: 900, color: 'var(--green-status)', fontSize: '1.2rem' }" />
                        </div>

                        <div v-if="!editingProduct" class="form-group" :style="{ marginTop: '16px' }">
                            <label class="form-label" :style="{ marginBottom: '8px', display: 'block' }">MATÉRIAS-PRIMAS (COMPOSIÇÃO / BOM)</label>

                            <div :style="{ display: 'flex', gap: '8px', marginBottom: '8px', alignItems: 'flex-end' }">
                                <div :style="{ flex: 2 }">
                                    <select class="form-control" v-model="matSelectId">
                                        <option value="">Selecione um insumo...</option>
                                        <option v-for="mat in unselectedMaterials" :key="mat.id" :value="mat.id">
                                            {{ mat.name.toUpperCase() }} (Estoque: {{ formatNumber(mat.stockQuantity, 2) }})
                                        </option>
                                    </select>
                                </div>
                                <div :style="{ flex: 1 }">
                                    <input class="form-control" type="number" step="0.0001" min="0.0001" placeholder="Qtd/UN" v-model="matSelectQty" :style="{ fontWeight: 700 }" />
                                </div>
                                <button type="button" class="btn btn-success btn-sm" @click="handleAddMaterialToList" :disabled="!matSelectId || !matSelectQty" :style="{ whiteSpace: 'nowrap', height: '38px' }">+ Adicionar</button>
                            </div>

                            <div v-if="selectedMaterials.length > 0" :style="{ border: '1px solid var(--border-color)', borderRadius: '6px', overflow: 'hidden', marginTop: '4px' }">
                                <table class="data-table" :style="{ margin: 0, fontSize: '0.82rem' }">
                                    <thead>
                                        <tr>
                                            <th :style="{ padding: '6px 10px' }">Insumo</th>
                                            <th :style="{ padding: '6px 10px', textAlign: 'right' }">Qtd/UN</th>
                                            <th :style="{ padding: '6px 10px', width: '60px', textAlign: 'center' }"></th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr v-for="m in selectedMaterials" :key="m.rawMaterialId">
                                            <td :style="{ padding: '6px 10px', fontWeight: 700 }">{{ m.rawMaterialName.toUpperCase() }}</td>
                                            <td :style="{ padding: '6px 10px', textAlign: 'right', fontWeight: 900, color: 'var(--blue-primary)' }">{{ formatNumber(m.quantity, 4) }}</td>
                                            <td :style="{ padding: '6px 10px', textAlign: 'center' }">
                                                <button type="button" class="btn btn-danger btn-sm" :style="{ padding: '2px 8px', fontSize: '0.75rem' }" @click="handleRemoveMaterialFromList(m.rawMaterialId)">X</button>
                                            </td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>

                            <div v-if="selectedMaterials.length === 0" :style="{ padding: '12px', textAlign: 'center', color: 'var(--text-muted)', fontSize: '0.82rem', border: '1px dashed var(--border-color)', borderRadius: '6px' }">
                                Nenhuma matéria-prima adicionada (opcional - pode ser adicionada depois)
                            </div>
                        </div>

                        <div class="modal-actions">
                            <button type="button" class="btn btn-outline" @click="productModalOpen = false">CANCELAR</button>
                            <button type="submit" class="btn btn-success" :disabled="saving">{{ saving ? 'PROCESSANDO...' : 'FINALIZAR APONTAMENTO' }}</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- Material Association Modal -->
        <div v-if="materialModalOpen" class="modal-overlay" @click="materialModalOpen = false">
            <div class="modal-content" @click.stop>
                <div class="modal-header" :style="{ backgroundColor: 'var(--green-status)', color: '#111' }">
                    <div class="modal-title">INSERIR NA ÁRVORE (BOM): {{ selectedProduct?.name?.toUpperCase() }}</div>
                    <button class="modal-close-btn" :style="{ color: '#111' }" @click="materialModalOpen = false">X</button>
                </div>
                <div class="modal-body">
                    <form @submit.prevent="handleAddMaterial">
                        <div class="form-group">
                            <label class="form-label">SELECIONAR INSUMO</label>
                            <select class="form-control" v-model="materialForm.rawMaterialId" required>
                                <option value="">Selecione um insumo...</option>
                                <option v-for="mat in unassociatedMaterials" :key="mat.id" :value="mat.id">
                                    {{ mat.name.toUpperCase() }} (Estoque Livre: {{ formatNumber(mat.stockQuantity, 4) }})
                                </option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label">CONSUMO POR UNIDADE (MT/UN)</label>
                            <input class="form-control" type="number" step="0.0001" min="0.0001" v-model="materialForm.quantity" required :style="{ fontWeight: 900, color: 'var(--blue-primary)' }" />
                        </div>
                        <div class="modal-actions">
                            <button type="button" class="btn btn-outline" @click="materialModalOpen = false">CANCELAR</button>
                            <button type="submit" class="btn btn-primary" :disabled="saving">{{ saving ? 'PROCESSANDO...' : 'CONFIRMAR ASSOCIAÇÃO' }}</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { productApi, rawMaterialApi } from '../api'
import { formatCurrency, formatNumber } from '../utils/format'
import { useToast } from '../composables/useToast'

const toast = useToast()

const products = ref([])
const availableMaterials = ref([])
const loading = ref(true)
const saving = ref(false)

const productModalOpen = ref(false)
const editingProduct = ref(null)
const productForm = ref({ name: '', value: '' })
const selectedMaterials = ref([])
const matSelectId = ref('')
const matSelectQty = ref('')

const materialModalOpen = ref(false)
const selectedProduct = ref(null)
const materialForm = ref({ rawMaterialId: '', quantity: '' })

const expandedId = ref(null)

const totalProducts = computed(() => products.value.length)
const productsWithComposition = computed(() => products.value.filter(p => p.rawMaterials && p.rawMaterials.length > 0).length)
const productsWithoutComposition = computed(() => totalProducts.value - productsWithComposition.value)
const highestValueProduct = computed(() => products.value.length > 0 ? Math.max(...products.value.map(p => p.value)) : 0)

const unselectedMaterials = computed(() => {
    const selectedIds = selectedMaterials.value.map(m => m.rawMaterialId)
    return availableMaterials.value.filter(m => !selectedIds.includes(m.id))
})

const unassociatedMaterials = computed(() => {
    if (!selectedProduct.value) return []
    const associatedIds = (selectedProduct.value.rawMaterials || []).map(rm => rm.rawMaterialId)
    return availableMaterials.value.filter(m => !associatedIds.includes(m.id))
})

async function loadData() {
    loading.value = true
    try {
        const [prods, mats] = await Promise.all([productApi.list(), rawMaterialApi.list()])
        products.value = prods
        availableMaterials.value = mats
    } catch (error) {
        toast.error('Erro ao carregar dados')
    } finally {
        loading.value = false
    }
}

function openCreateProduct() {
    editingProduct.value = null
    productForm.value = { name: '', value: '' }
    selectedMaterials.value = []
    matSelectId.value = ''
    matSelectQty.value = ''
    productModalOpen.value = true
}

function openEditProduct(product) {
    editingProduct.value = product
    productForm.value = { name: product.name, value: String(product.value) }
    selectedMaterials.value = []
    productModalOpen.value = true
}

function handleAddMaterialToList() {
    if (!matSelectId.value || !matSelectQty.value || parseFloat(matSelectQty.value) <= 0) return
    const matId = parseInt(matSelectId.value)
    if (selectedMaterials.value.some(m => m.rawMaterialId === matId)) {
        toast.error('Esta matéria-prima já foi adicionada')
        return
    }
    const mat = availableMaterials.value.find(m => m.id === matId)
    selectedMaterials.value.push({
        rawMaterialId: matId,
        rawMaterialName: mat?.name || '',
        quantity: parseFloat(matSelectQty.value)
    })
    matSelectId.value = ''
    matSelectQty.value = ''
}

function handleRemoveMaterialFromList(rawMaterialId) {
    selectedMaterials.value = selectedMaterials.value.filter(m => m.rawMaterialId !== rawMaterialId)
}

async function handleProductSubmit() {
    saving.value = true
    try {
        if (editingProduct.value) {
            const payload = { name: productForm.value.name.trim(), value: parseFloat(productForm.value.value) }
            await productApi.update(editingProduct.value.id, payload)
            toast.success('Produto atualizado')
        } else {
            const payload = {
                name: productForm.value.name.trim(),
                value: parseFloat(productForm.value.value),
                rawMaterials: selectedMaterials.value.map(m => ({
                    rawMaterialId: m.rawMaterialId,
                    quantity: m.quantity
                }))
            }
            await productApi.create(payload)
            toast.success('Produto cadastrado')
        }
        productModalOpen.value = false
        loadData()
    } catch (error) {
        toast.error(error.message)
    } finally {
        saving.value = false
    }
}

async function handleDeleteProduct(id) {
    if (!window.confirm('Excluir este produto?')) return
    try {
        await productApi.delete(id)
        toast.success('Produto excluído')
        loadData()
    } catch (error) {
        toast.error(error.message)
    }
}

function openAddMaterial(product) {
    selectedProduct.value = product
    materialForm.value = { rawMaterialId: '', quantity: '' }
    materialModalOpen.value = true
}

async function handleAddMaterial() {
    saving.value = true
    const payload = { rawMaterialId: parseInt(materialForm.value.rawMaterialId), quantity: parseFloat(materialForm.value.quantity) }
    try {
        await productApi.addRawMaterial(selectedProduct.value.id, payload)
        toast.success('Composição atualizada')
        materialModalOpen.value = false
        loadData()
    } catch (error) {
        toast.error(error.message)
    } finally {
        saving.value = false
    }
}

async function handleRemoveMaterial(productId, associationId) {
    if (!window.confirm('Remover esta matéria-prima da composição?')) return
    try {
        await productApi.removeRawMaterial(productId, associationId)
        toast.success('Removido')
        loadData()
    } catch (error) {
        toast.error(error.message)
    }
}

onMounted(() => loadData())
</script>
