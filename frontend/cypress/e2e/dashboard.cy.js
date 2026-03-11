describe('Dashboard Page', () => {
    beforeEach(() => {
        cy.visit('/');
    });

    it('displays the page header', () => {
        cy.get('.dashboard-header').should('contain.text', 'Painel Principal de Gestão');
    });

    it('displays KPI cards', () => {
        cy.get('.kpi-card').should('have.length.at.least', 3);
    });

    it('displays Mix de Produtos card', () => {
        cy.contains('Mix de Produtos').should('be.visible');
        cy.contains('Produtos Cadastrados').should('be.visible');
    });

    it('displays Base de Insumos card', () => {
        cy.contains('Base de Insumos').should('be.visible');
        cy.contains('Matérias-Primas Únicas').should('be.visible');
    });

    it('displays Capacidade Imediata card', () => {
        cy.contains('Capacidade Imediata').should('be.visible');
        cy.contains('Unidades Produzíveis').should('be.visible');
    });

    it('displays operational instructions', () => {
        cy.contains('Instruções de Operação Diária').should('be.visible');
        cy.contains('APONTAMENTO DE MATÉRIAS-PRIMAS').should('be.visible');
        cy.contains('SETUP DE PRODUTOS').should('be.visible');
        cy.contains('FILA DE PRODUÇÃO').should('be.visible');
    });

    it('displays info banners', () => {
        cy.get('.info-banner-grid').should('be.visible');
    });

    it('can click Atualizar Indicadores button', () => {
        cy.contains('Atualizar Indicadores').should('be.visible').click();
        // After clicking, data reloads (KPIs should still be present)
        cy.get('.kpi-card').should('have.length.at.least', 3);
    });
});
