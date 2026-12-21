# Web: reporte de daños urbanos

Mapa (React + TypeScript + Leaflet) con login, detalle y filtros por categoría y estado.
Consume la API de Django desplegada en `https://mateosorio016.pythonanywhere.com/api`.

## Ejecutar
```bash
npm install
cp .env.example .env   # opcional: cambiar VITE_API_URL
npm run dev
```
Si el navegador bloquea las peticiones por CORS, usar `VITE_API_URL=/api` en `.env`:
el servidor de Vite reenvía `/api` a PythonAnywhere (solo en `npm run dev`).

## Autenticación (JWT)
1. `POST /auth/login/` con `{ username, password }` (usuario o correo) devuelve `access`, `refresh` y `usuario`.
2. La sesión se guarda en `localStorage` (`src/api/session.ts`).
3. Todas las peticiones usan `apiFetch`/`apiGet` (`src/api/client.ts`), que agregan
   `Authorization: Bearer <access>`.
4. Si la API responde 401 se renueva el token con `POST /auth/refresh/` y se repite la petición;
   si el refresh también falla se cierra la sesión y se vuelve al login.

## Endpoints usados
| Endpoint | Archivo |
|---|---|
| `POST /auth/login/`, `POST /auth/refresh/` | `src/api/client.ts` |
| `GET /categorias/` | `src/api/categoriasApi.ts` |
| `GET /reportes/?page=N` (recorre todas las páginas) | `src/api/reportsApi.ts` |

El administrador ve todos los reportes; un ciudadano solo ve los suyos.

## Pruebas
```bash
npm run coverage   # unitarias y de componentes (la API se simula con fetch falso)
```
Las pruebas e2e de `e2e/` asumían datos de ejemplo sin login; deben actualizarse para iniciar sesión
con un usuario de prueba antes de revisar el mapa.

## Requisito en el backend
`CORS_ALLOWED_ORIGINS` (variable de entorno en PythonAnywhere) debe incluir el origen de la web,
por ejemplo `http://localhost:5173` en desarrollo y el dominio final en producción.
