import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';
import workstation from './workstation.mjs';

export default defineConfig({
  plugins: [react(), workstation()],
  server: { port: 5173, strictPort: true },
});
