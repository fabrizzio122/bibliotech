// Datos únicos por ejecución para que los flujos no choquen con ISBN o DNI ya registrados
Cypress.Commands.add('isbnUnico', () => cy.wrap('978' + String(Date.now()).slice(-10)));
Cypress.Commands.add('dniUnico', () => cy.wrap(String(Math.floor(10000000 + Math.random() * 89999999))));

// Crea datos por API (más rápido y estable que por la interfaz) para preparar un flujo
Cypress.Commands.add('crearLibroApi', (libro) =>
  cy.request('POST', `${Cypress.env('api')}/libros`, libro).its('body'),
);
Cypress.Commands.add('crearEstudianteApi', (estudiante) =>
  cy.request('POST', `${Cypress.env('api')}/estudiantes`, estudiante).its('body'),
);
