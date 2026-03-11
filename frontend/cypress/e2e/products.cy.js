describe('Products CRUD + BOM', () => {
    beforeEach(() => {
        cy.visit('/products');
    });

    it('displays the page header', () => {
        cy.get('.dashboard-header').should('contain.text', 'Engenharia de Produtos');
    });

    it('displays KPI cards', () => {
        cy.get('.kpi-card').should('have.length.at.least', 3);
        cy.contains('Referências Ativas').should('be.visible');
    });

    it('displays the products table', () => {
        cy.get('.data-table').should('be.visible');
        cy.contains('Descrição do Produto Final').should('be.visible');
        cy.contains('Valor de Tabela').should('be.visible');
    });

    it('opens create modal when clicking Adicionar Referência', () => {
        cy.contains('+ Adicionar Referência').click();
        cy.get('.modal-overlay').should('be.visible');
        cy.contains('CADASTRO DE NOVA REFERÊNCIA').should('be.visible');
    });

    it('can create a product without raw materials', () => {
        const productName = `CYPRESS_PROD_${Date.now()}`;

        cy.contains('+ Adicionar Referência').click();
        cy.get('.modal-overlay').should('be.visible');

        // Fill form
        cy.get('.modal-body input[type="text"]').clear().type(productName);
        cy.get('.modal-body input[type="number"]').first().clear().type('99.90');

        // Submit without adding raw materials
        cy.contains('FINALIZAR APONTAMENTO').click();

        // Verify toast
        cy.get('.toast-success').should('be.visible');

        // Verify product in table
        cy.contains(productName.toUpperCase()).should('be.visible');
    });

    it('can create a product with raw materials', () => {
        // First, ensure there are raw materials to select
        cy.visit('/raw-materials');
        const matName = `BOM_MAT_${Date.now()}`;
        cy.contains('+ Adicionar Novo').click();
        cy.get('.modal-body input[type="text"]').clear().type(matName);
        cy.get('.modal-body input[type="number"]').clear().type('500');
        cy.contains('FINALIZAR APONTAMENTO').click();
        cy.get('.toast-success').should('be.visible');
        cy.get('.modal-overlay').should('not.exist');

        // Now go to products page
        cy.visit('/products');
        const productName = `PROD_WITH_BOM_${Date.now()}`;

        cy.contains('+ Adicionar Referência').click();
        cy.get('.modal-overlay').should('be.visible');

        // Fill product data
        cy.get('.modal-body input[type="text"]').clear().type(productName);
        cy.get('.modal-body input[type="number"]').first().clear().type('150.00');

        // Select a raw material from dropdown
        cy.get('.modal-body select').select(1); // first option after "Selecione"
        cy.get('.modal-body input[placeholder="Qtd/UN"]').clear().type('2.5');
        cy.contains('+ Adicionar').click();

        // Verify material appears in the inline table
        cy.get('.modal-body .data-table').should('be.visible');

        // Submit
        cy.contains('FINALIZAR APONTAMENTO').click();
        cy.get('.toast-success').should('be.visible');

        // Verify product in table with BOM status
        cy.contains(productName.toUpperCase()).should('be.visible');
    });

    it('can expand BOM view for a product', () => {
        // Find any product with a VER BOM button
        cy.get('.data-table tbody tr').first().within(() => {
            cy.contains('VER BOM').click();
        });

        // The expanded row should appear
        cy.contains('ESTRUTURA DE PRODUTO').should('be.visible');
    });

    it('can edit a product', () => {
        const editName = `EDIT_PROD_${Date.now()}`;
        cy.contains('+ Adicionar Referência').click();
        cy.get('.modal-body input[type="text"]').clear().type(editName);
        cy.get('.modal-body input[type="number"]').first().clear().type('50');
        cy.contains('FINALIZAR APONTAMENTO').click();
        cy.get('.toast-success').should('be.visible');
        cy.get('.modal-overlay').should('not.exist');

        // Click edit
        cy.contains(editName.toUpperCase())
            .parents('tr')
            .within(() => {
                cy.contains('EDITAR').click();
            });

        cy.contains('APONTAMENTO DE EDIÇÃO').should('be.visible');

        // Change value
        cy.get('.modal-body input[type="number"]').clear().type('75.50');
        cy.contains('FINALIZAR APONTAMENTO').click();
        cy.get('.toast-success').should('be.visible');
    });

    it('can delete a product', () => {
        const deleteName = `DEL_PROD_${Date.now()}`;
        cy.contains('+ Adicionar Referência').click();
        cy.get('.modal-body input[type="text"]').clear().type(deleteName);
        cy.get('.modal-body input[type="number"]').first().clear().type('25');
        cy.contains('FINALIZAR APONTAMENTO').click();
        cy.get('.toast-success').should('be.visible');
        cy.get('.modal-overlay').should('not.exist');

        // Delete
        cy.contains(deleteName.toUpperCase())
            .parents('tr')
            .within(() => {
                cy.contains('EXCLUIR').click();
            });

        cy.get('.toast-success').should('be.visible');
        cy.contains(deleteName.toUpperCase()).should('not.exist');
    });

    it('shows product without BOM as BOM VAZIA', () => {
        const noBomName = `NO_BOM_${Date.now()}`;
        cy.contains('+ Adicionar Referência').click();
        cy.get('.modal-body input[type="text"]').clear().type(noBomName);
        cy.get('.modal-body input[type="number"]').first().clear().type('10');
        cy.contains('FINALIZAR APONTAMENTO').click();
        cy.get('.toast-success').should('be.visible');
        cy.get('.modal-overlay').should('not.exist');

        cy.contains(noBomName.toUpperCase())
            .parents('tr')
            .within(() => {
                cy.contains('BOM VAZIA').should('be.visible');
            });
    });
});
