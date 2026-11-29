// Flujo 2 · Registrar un estudiante (RN-02): queda ACTIVO y se puede elegir para un préstamo
describe('Flujo 2 · Registrar estudiante', () => {
  beforeEach(() => cy.visit('/prestamos'));

  it('registra un estudiante con estado ACTIVO', () => {
    cy.dniUnico().then((dni) => {
      cy.get('[data-cy=dni]').type(dni);
      cy.get('[data-cy=nombre]').type('María Condori');
      cy.get('[data-cy=btn-estudiante]').click();

      cy.get('[data-cy=mensaje]').should('contain', 'María Condori registrado (ACTIVO)');
      cy.get('[data-cy=select-estudiante]').should('contain', dni);
    });
  });

  it('rechaza un DNI repetido con el mensaje del backend', () => {
    cy.dniUnico().then((dni) => {
      cy.crearEstudianteApi({ dni, nombre: 'Primero' });
      cy.get('[data-cy=dni]').type(dni);
      cy.get('[data-cy=nombre]').type('Duplicado');
      cy.get('[data-cy=btn-estudiante]').click();

      cy.get('[data-cy=error]').should('contain', `Ya existe un estudiante con el DNI ${dni}`);
    });
  });
});
