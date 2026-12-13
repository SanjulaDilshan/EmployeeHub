import { defineConfig } from "cypress";

export default defineConfig({
  projectId: '1pk3xy',
  allowCypressEnv: false,

  e2e: {
    setupNodeEvents(on, config) {
      // implement node event listeners here
    },
  },
});
