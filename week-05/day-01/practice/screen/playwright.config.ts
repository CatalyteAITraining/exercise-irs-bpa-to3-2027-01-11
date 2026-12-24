import { defineConfig } from '@playwright/test';

export default defineConfig({
  testDir: 'e2e',
  timeout: 20_000,
  // The terminal says what failed. The report can be read later in a browser: npm run report
  reporter: [['list'], ['html', { open: 'never' }]],
  // Starts the page for the test, and stops it afterward.
  webServer: { command: 'npm run dev', url: 'http://localhost:5173', reuseExistingServer: true },
  use: {
    // The test runs on the same machine as the page, so localhost is right here.
    baseURL: 'http://localhost:5173',
    // Set PW_CHANNEL to chrome or msedge to use a browser that is already installed.
    channel: process.env.PW_CHANNEL,
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
  },
});
