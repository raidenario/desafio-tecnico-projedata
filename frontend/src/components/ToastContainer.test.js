import { mount } from '@vue/test-utils'
import ToastContainer from './ToastContainer.vue'

describe('ToastContainer', () => {
    it('renders nothing when toasts array is empty', () => {
        const wrapper = mount(ToastContainer, { props: { toasts: [] } })
        expect(wrapper.find('.toast-container').exists()).toBe(false)
    })

    it('renders a success toast', () => {
        const toasts = [{ id: 1, message: 'Produto criado', type: 'success' }]
        const wrapper = mount(ToastContainer, { props: { toasts } })
        expect(wrapper.text()).toContain('Produto criado')
    })

    it('renders an error toast', () => {
        const toasts = [{ id: 2, message: 'Erro ao salvar', type: 'error' }]
        const wrapper = mount(ToastContainer, { props: { toasts } })
        expect(wrapper.text()).toContain('Erro ao salvar')
    })

    it('renders an info toast', () => {
        const toasts = [{ id: 3, message: 'Informação', type: 'info' }]
        const wrapper = mount(ToastContainer, { props: { toasts } })
        expect(wrapper.text()).toContain('Informação')
    })

    it('renders multiple toasts', () => {
        const toasts = [
            { id: 1, message: 'Primeiro', type: 'success' },
            { id: 2, message: 'Segundo', type: 'error' },
            { id: 3, message: 'Terceiro', type: 'info' },
        ]
        const wrapper = mount(ToastContainer, { props: { toasts } })
        expect(wrapper.text()).toContain('Primeiro')
        expect(wrapper.text()).toContain('Segundo')
        expect(wrapper.text()).toContain('Terceiro')
    })

    it('applies correct CSS class based on toast type', () => {
        const toasts = [{ id: 1, message: 'Teste', type: 'success' }]
        const wrapper = mount(ToastContainer, { props: { toasts } })
        expect(wrapper.find('.toast-success').exists()).toBe(true)
    })
})
