/** URL base de la API (termina en /api). Se puede cambiar con VITE_API_URL en el archivo .env. */
export const DEFAULT_API_URL = 'https://mateosorio016.pythonanywhere.com/api';

export const API_URL: string = (import.meta.env.VITE_API_URL || DEFAULT_API_URL).replace(/\/$/, '');
