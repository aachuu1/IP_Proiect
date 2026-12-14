import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import basicSsl from '@vitejs/plugin-basic-ssl';

// npm run dev:https porneste pe https, necesar pentru camera de pe telefon
export default defineConfig(({ mode }) => ({
  plugins: [react(), ...(mode === 'https' ? [basicSsl()] : [])],
  server: {
    host: true,
    port: 5173,
    // cererile catre /api merg la backend-ul Spring Boot
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
}));
