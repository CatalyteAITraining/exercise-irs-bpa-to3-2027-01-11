import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';
import workstation from './workstation.mjs';

export default defineConfig({
  plugins: [react(), workstation()],
  server: {
    port: 5173,
    strictPort: true,
    // The browser knows one address only, the screen's. Vite passes these two paths on to the other two programs.
    proxy: {
      '/api': 'http://localhost:8080',
      // changeOrigin false: the sign-in server must see the address that the browser used, and send it back there.
      '/sign-in': { target: 'http://localhost:9000', changeOrigin: false },
    },
  },
});
