// Flujo 1 · Registrar un libro y verlo en la lista (Pantalla 1, RN-01)
describe('Flujo 1 · Catálogo de libros', () => {
  beforeEach(() => cy.visit('/libros'));

  it('registra un libro y aparece en la lista como DISPONIBLE', () => {
    cy.isbnUnico().then((isbn) => {
      cy.get('[data-cy=isbn]').type(isbn);
      cy.get('[data-cy=titulo]').type('Pruebas de Software con Cypress');
      cy.get('[data-cy=autor]').type('Equipo QA');
      cy.get('[data-cy=ejemplares]').clear().type('2');
      cy.get('[data-cy=btn-registrar]').click();

      cy.get('[data-cy=mensaje]').should('contain', 'registrado');
      cy.contains('[data-cy=fila-libro]', isbn)
        .should('contain', 'Pruebas de Software con Cypress')
        .and('contain', 'DISPONIBLE');
      cy.screenshot('flujo1-libro-registrado', { capture: 'viewport' });
    });
  });

  it('muestra los errores de validación si falta el ISBN o hay ejemplares negativos', () => {
    cy.get('[data-cy=titulo]').type('Sin ISBN');
    cy.get('[data-cy=autor]').type('Autor');
    cy.get('[data-cy=ejemplares]').clear().type('-3');
    cy.get('[data-cy=btn-registrar]').click();

    cy.get('[data-cy=error-isbn]').should('contain', 'El ISBN es obligatorio');
    cy.get('[data-cy=error-ejemplares]').should('contain', 'no pueden ser negativos');
    cy.contains('[data-cy=fila-libro]', 'Sin ISBN').should('not.exist');
  });
});
