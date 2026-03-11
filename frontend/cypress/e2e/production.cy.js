describe('Production Page', () => {
    beforeEach(() => {
        cy.visit('/production');
    });

    it('displays the page header', () => {
        cy.get('.dashboard-header').should('contain.text', 'Produção');
    });

    it('displays KPI cards or production info', () => {
        cy.get('.kpi-card').should('have.length.at.least', 1);
    });

    it('shows production suggestions table or empty state', () => {
        cy.get('.table-panel').should('be.visible');
    });

    it('can refresh data with Atualizar button', () => {
        cy.contains('Atualizar').should('be.visible').click();
        // Page should still be functional after refresh
        cy.get('.dashboard-header').should('contain.text', 'Produção');
    });
});
