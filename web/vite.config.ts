/// <reference types="vitest/config" />
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    // Con VITE_API_URL=/api las peticiones pasan por aquí y el navegador no exige CORS.
    proxy: {
      '/api': { target: 'https://mateosorio016.pythonanywhere.com', changeOrigin: true, secure: true },
    },
  },
  test: {
    environment: 'jsdom',
    include: ['src/**/*.test.{ts,tsx}'],
    coverage: { reporter: ['text', 'lcov'], include: ['src/**'], exclude: ['src/main.tsx', 'src/test/**'] },
  },
});
