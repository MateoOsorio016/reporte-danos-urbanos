# Web pública: reporte de daños urbanos

Mapa (React + TypeScript + Leaflet) con detalle y filtros por categoría y estado.

## Ejecutar
```bash
npm install
npm run dev          # sin .env usa datos de ejemplo
```
Para usar la API: copiar `.env.example` a `.env` y definir `VITE_API_URL`.

## Pruebas
```bash
npm run coverage                  # unitarias y de componentes (genera coverage/lcov.info para SonarQube)
npm run build && npm run preview  # terminal 1
pip install selenium pytest && pytest e2e   # terminal 2 (requiere Chrome)
```

## Contrato esperado de la API (por confirmar)
`GET {VITE_API_URL}/reports/` público, sin token; lista o paginación DRF.

| Campo | Valores |
|---|---|
| id, description, address, photo (URL o null), created_at | |
| latitude, longitude | número o texto |
| category | pothole, lighting, trash, other |
| status | pending, in_review, in_progress, resolved |

La API debe permitir CORS desde el dominio de la web y no debe publicar reportes rechazados ni datos del ciudadano.
