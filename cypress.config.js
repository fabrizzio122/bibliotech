const { defineConfig } = require('cypress');

// Requiere el backend en :8080 y el frontend en :4200 (ng serve con proxy.conf.json)
module.exports = defineConfig({
  e2e: {
    baseUrl: 'http://localhost:4200',
    specPattern: 'e2e/**/*.cy.js',
    supportFile: 'e2e/support/e2e.js',
    screenshotsFolder: 'docs/evidencias/cypress',
    video: false,
    env: { api: 'http://localhost:8080/api' },
  },
});
