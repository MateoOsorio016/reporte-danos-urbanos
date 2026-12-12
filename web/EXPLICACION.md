# Parte de Vanesa: explicación

## Qué hace
Una web pública que muestra los reportes de daños urbanos como pines en un mapa. El color del pin indica el estado: rojo pendiente, naranja en revisión, azul en proceso y verde resuelto. Al tocar un pin o un elemento de la lista se ve el detalle. Se puede filtrar por categoría y estado.

## Cómo correrla
Requiere Node.js (se probó con la versión 22).

```bash
cd web
npm install
npm run dev
```
Abrir la dirección que muestra la consola. Sin configurar nada usa 4 reportes ficticios.

## Cómo fluye la información
1. `main.tsx` arranca la aplicación (`App.tsx`).
2. `useReports` pide los reportes y controla los estados de carga y error.
3. `fetchReports` consulta la API, o devuelve los datos de ejemplo si no hay URL.
4. `mapReport` convierte cada respuesta al formato interno.
5. `App` guarda los filtros y el reporte seleccionado, y aplica `filterReports`.
6. El mapa, la lista y el detalle dibujan el resultado.

## Archivos (en `web/src`)
| Archivo | Para qué sirve |
|---|---|
| `domain/report.ts` | Categorías, estados, colores, tipos y filtro |
| `api/reportsApi.ts` | Consulta la API y recorre las páginas |
| `api/mapReport.ts` | Único lugar que conoce los nombres de campos de la API |
| `api/sampleReports.ts` | Datos ficticios |
| `hooks/useReports.ts` | Carga, error y cancelación de la consulta |
| `components/ReportMap.tsx` | Mapa Leaflet y pines |
| `components/FilterBar.tsx` | Los dos filtros |
| `components/ReportList.tsx` | Lista accesible con teclado |
| `components/ReportDetail.tsx` | Foto, descripción, dirección y estado |
| `styles.css` | Diseño, adaptable a pantallas pequeñas |

## Pruebas
```bash
npm run coverage          # 9 pruebas con Vitest
npm run build
npm run preview           # dejar abierto
# en otra terminal, dentro de web/ (requiere Python y Chrome):
pip install selenium pytest
pytest e2e                # 4 pruebas con Selenium
```
Las pruebas de Selenium usan los datos de ejemplo, así que se ejecutan sin `VITE_API_URL`.

## Conectar con la API
Copiar `web/.env.example` a `web/.env`, escribir `VITE_API_URL=https://.../api` y reiniciar `npm run dev`. El contrato supuesto está en `web/README.md` y Mateo debe confirmarlo.

## Preguntas para preparar el video
- **¿Por qué Leaflet?** Es una librería de mapas gratuita; las imágenes del mapa vienen de OpenStreetMap.
- **¿Qué pasa si la API falla?** Se muestra el mensaje "No fue posible cargar los reportes".
- **¿Qué pasa si cambian los nombres de la API?** Se ajusta `mapReport.ts`; si cambia la paginación o la ruta, `reportsApi.ts`.
- **¿Por qué hay una lista además del mapa?** Para poder elegir reportes con teclado.

## Pendiente
- Probar con la API real y confirmar que el mapa de calles carga.
- Correr Selenium en tu equipo y SonarQube en el repositorio.
- Responder las preguntas de reflexión y confirmar tus apartados del Capítulo 1.
- Subir el código desde tu cuenta, en tu rama, con pull request.
