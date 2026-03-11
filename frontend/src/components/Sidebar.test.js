import { mount } from '@vue/test-utils'
import Sidebar from './Sidebar.vue'

// Mock vue-router composable
vi.mock('vue-router', () => ({
    useRoute: () => ({ path: '/' }),
}))

// RouterLink stub that renders an <a> tag
const RouterLinkStub = {
    name: 'RouterLink',
    props: ['to'],
    template: '<a :href="to" @click="$emit(\'click\')"><slot /></a>',
}

function renderSidebar(props = {}) {
    return mount(Sidebar, {
        props: {
            isOpen: true,
            darkMode: false,
            ...props,
        },
        global: {
            stubs: {
                'router-link': RouterLinkStub,
            },
        },
    })
}

describe('Sidebar', () => {
    it('renders navigation links', () => {
        const wrapper = renderSidebar()
        expect(wrapper.text()).toContain('Início')
        expect(wrapper.text()).toContain('Apontamento (Matérias)')
        expect(wrapper.text()).toContain('Setup (Produtos)')
        expect(wrapper.text()).toContain('Fila (Produção)')
    })

    it('renders brand name', () => {
        const wrapper = renderSidebar()
        expect(wrapper.text()).toContain('Autoflex')
    })

    it('shows dark mode toggle button', () => {
        const wrapper = renderSidebar({ darkMode: false })
        expect(wrapper.text()).toContain('Mudar para Escuro')
    })

    it('shows light mode toggle when dark mode is on', () => {
        const wrapper = renderSidebar({ darkMode: true })
        expect(wrapper.text()).toContain('Mudar para Claro')
    })

    it('emits toggle-dark-mode on button click', async () => {
        const wrapper = renderSidebar()
        await wrapper.find('.theme-toggle').trigger('click')
        expect(wrapper.emitted('toggle-dark-mode')).toHaveLength(1)
    })

    it('emits close when close button is clicked', async () => {
        const wrapper = renderSidebar()
        await wrapper.find('.close-sidebar-btn').trigger('click')
        expect(wrapper.emitted('close')).toHaveLength(1)
    })

    it('has correct nav link paths', () => {
        const wrapper = renderSidebar()
        const links = wrapper.findAll('a')
        const paths = links.map(link => link.attributes('href')).filter(Boolean)
        expect(paths).toContain('/')
        expect(paths).toContain('/raw-materials')
        expect(paths).toContain('/products')
        expect(paths).toContain('/production')
    })

    it('applies open class when isOpen is true', () => {
        const wrapper = renderSidebar({ isOpen: true })
        expect(wrapper.find('.sidebar').classes()).toContain('open')
    })

    it('does not apply open class when isOpen is false', () => {
        const wrapper = renderSidebar({ isOpen: false })
        expect(wrapper.find('.sidebar').classes()).not.toContain('open')
    })
})
