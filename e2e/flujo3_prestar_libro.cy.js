// Flujo 3 · Prestar un libro y ver bajar sus ejemplares; devolverlo y verlos subir (RN-03, RN-04)
describe('Flujo 3 · Préstamo y devolución', () => {
  let libro;
  let estudiante;

  beforeEach(() => {
    cy.isbnUnico().then((isbn) =>
      cy.crearLibroApi({ isbn, titulo: `Libro E2E ${isbn}`, autor: 'Autor E2E', ejemplaresDisponibles: 1 })
        .then((l) => (libro = l)),
    );
    cy.dniUnico().then((dni) =>
      cy.crearEstudianteApi({ dni, nombre: `Lector ${dni}` }).then((e) => (estudiante = e)),
    );
    cy.visit('/prestamos');
  });

  const filaDelLibro = () => cy.contains('[data-cy=fila-ejemplar]', libro.isbn);

  it('al prestar baja un ejemplar; sin ejemplares se rechaza; al devolver sube', () => {
    filaDelLibro().find('[data-cy=ejemplares-libro]').should('have.text', '1');

    // Prestar: 1 → 0
    cy.get('[data-cy=select-estudiante]').select(`${estudiante.dni} · ${estudiante.nombre} (ACTIVO)`);
    cy.get('[data-cy=select-libro]').find('option').contains(libro.isbn).then((op) => {
      cy.get('[data-cy=select-libro]').select(op.text());
    });
    cy.get('[data-cy=btn-prestar]').click();
    cy.get('[data-cy=mensaje]').should('contain', 'Préstamo registrado');
    filaDelLibro().find('[data-cy=ejemplares-libro]').should('have.text', '0');
    filaDelLibro().should('contain', 'NO DISPONIBLE');

    // Otro préstamo del mismo libro: rechazado por RN-03
    cy.get('[data-cy=btn-prestar]').click();
    cy.get('[data-cy=error]').should('contain', 'El libro no tiene ejemplares disponibles');
    cy.screenshot('flujo3-prestamo-sin-ejemplares', { capture: 'fullPage' });

    // Devolver: 0 → 1 y el préstamo pasa a DEVUELTO
    cy.contains('[data-cy=fila-prestamo]', libro.titulo).find('[data-cy=btn-devolver]').click();
    cy.get('[data-cy=mensaje]').should('contain', 'devuelto');
    cy.contains('[data-cy=fila-prestamo]', libro.titulo).find('[data-cy=estado-prestamo]').should('have.text', 'DEVUELTO');
    filaDelLibro().find('[data-cy=ejemplares-libro]').should('have.text', '1');
  });
});
