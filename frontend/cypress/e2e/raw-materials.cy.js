describe('Raw Materials CRUD', () => {
    beforeEach(() => {
        cy.visit('/raw-materials');
    });

    it('displays the page header', () => {
        cy.get('.dashboard-header').should('contain.text', 'Almoxarifado central');
    });

    it('displays KPI cards', () => {
        cy.get('.kpi-card').should('have.length.at.least', 3);
        cy.contains('Matérias-Primas Únicas').should('be.visible');
    });

    it('displays the data table', () => {
        cy.get('.data-table').should('be.visible');
        cy.contains('Descrição do Insumo').should('be.visible');
        cy.contains('Qtd. Real').should('be.visible');
    });

    it('opens create modal when clicking Adicionar Novo', () => {
        cy.contains('+ Adicionar Novo').click();
        cy.get('.modal-overlay').should('be.visible');
        cy.contains('CADASTRO DE NOVO INSUMO').should('be.visible');
    });

    it('can create a new raw material', () => {
        const materialName = `CYPRESS_MAT_${Date.now()}`;

        cy.contains('+ Adicionar Novo').click();
        cy.get('.modal-overlay').should('be.visible');

        // Fill form
        cy.get('.modal-body input[type="text"]').clear().type(materialName);
        cy.get('.modal-body input[type="number"]').clear().type('100.5');

        // Submit
        cy.contains('FINALIZAR APONTAMENTO').click();

        // Verify toast
        cy.get('.toast-success').should('be.visible');

        // Verify material appears in table
        cy.contains(materialName.toUpperCase()).should('be.visible');
    });

    it('can edit a raw material', () => {
        // First create one to edit
        const originalName = `EDIT_TEST_${Date.now()}`;
        cy.contains('+ Adicionar Novo').click();
        cy.get('.modal-body input[type="text"]').clear().type(originalName);
        cy.get('.modal-body input[type="number"]').clear().type('200');
        cy.contains('FINALIZAR APONTAMENTO').click();
        cy.get('.toast-success').should('be.visible');

        // Wait for modal to close
        cy.get('.modal-overlay').should('not.exist');

        // Click edit on the created material
        cy.contains(originalName.toUpperCase())
            .parents('tr')
            .within(() => {
                cy.contains('EDITAR').click();
            });

        // Modal should show editing
        cy.contains('APONTAMENTO DE EDIÇÃO').should('be.visible');

        // Change quantity
        cy.get('.modal-body input[type="number"]').clear().type('999');
        cy.contains('FINALIZAR APONTAMENTO').click();
        cy.get('.toast-success').should('be.visible');
    });

    it('can delete a raw material', () => {
        const deleteName = `DELETE_TEST_${Date.now()}`;
        cy.contains('+ Adicionar Novo').click();
        cy.get('.modal-body input[type="text"]').clear().type(deleteName);
        cy.get('.modal-body input[type="number"]').clear().type('50');
        cy.contains('FINALIZAR APONTAMENTO').click();
        cy.get('.toast-success').should('be.visible');
        cy.get('.modal-overlay').should('not.exist');

        // Delete it
        cy.contains(deleteName.toUpperCase())
            .parents('tr')
            .within(() => {
                cy.contains('EXCLUIR').click();
            });

        // Verify toast
        cy.get('.toast-success').should('be.visible');

        // Verify material is gone
        cy.contains(deleteName.toUpperCase()).should('not.exist');
    });

    it('can close modal with X button', () => {
        cy.contains('+ Adicionar Novo').click();
        cy.get('.modal-overlay').should('be.visible');
        cy.get('.modal-close-btn').click();
        cy.get('.modal-overlay').should('not.exist');
    });

    it('can close modal by clicking overlay', () => {
        cy.contains('+ Adicionar Novo').click();
        cy.get('.modal-overlay').should('be.visible');
        cy.get('.modal-overlay').click({ force: true });
        cy.get('.modal-overlay').should('not.exist');
    });

    it('shows status indicators for stock levels', () => {
        // Status indicators should exist (Suficiente, Baixo, or Zerado)
        cy.get('.data-table tbody tr').then($rows => {
            if ($rows.length > 0) {
                cy.get('.status-indicator').should('have.length.at.least', 1);
            }
        });
    });
});
