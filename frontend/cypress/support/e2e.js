// Support file for Cypress E2E tests
// Custom commands and global hooks

Cypress.on('uncaught:exception', () => {
    // Prevent Cypress from failing on uncaught exceptions from the app
    return false;
});
