import axios from "axios";

// URL de la API tomada de .env (VITE_API_URL)
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? "http://localhost:8000/api",
});
