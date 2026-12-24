import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';
import workstation from './workstation.mjs';

export default defineConfig({
  plugins: [react(), workstation()],
  // The screen asks /api on its own address, and Vite passes the request on to the service.
  server: { port: 5173, strictPort: true, proxy: { '/api': 'http://localhost:8080' } },
});
