# Informe de resultados de pruebas web

## 1. Información general

- Proyecto: Reporte de Daños Urbanos.
- Tipo de pruebas: pruebas automatizadas de interfaz web (E2E).
- Herramientas: Selenium y pytest.
- Archivo de pruebas: web/e2e/test_map.py.
- Fecha de ejecución: 24 de diciembre de 2026.
- Entorno: ejecución local con Google Chrome en modo headless.

## 2. Resumen de resultados

Se ejecutaron cuatro escenarios de prueba automatizados, implementados mediante tres funciones de prueba en pytest. Una de estas funciones utiliza parametrización para cubrir dos escenarios.

- Casos ejecutados: 4.
- Casos aprobados: 4.
- Casos fallidos: 0.
- Errores de ejecución reportados por pytest: 0.
- Casos omitidos: 0.

Resultado general: todos los casos ejecutados fueron aprobados.

## 3. Resultados por caso de prueba

| Identificador | Caso de prueba | Resultado |
|---|---|---|
| CP-WEB-01 | Visualización de un marcador por reporte | Aprobado |
| CP-WEB-02 | Filtrado de reportes por categoría | Aprobado |
| CP-WEB-03 | Filtrado de reportes por estado | Aprobado |
| CP-WEB-04 | Apertura del detalle al seleccionar un marcador | Aprobado |

## 4. Resultado de ejecución

La ejecución local de la suite presentó el siguiente resumen:

    4 passed in 17.19s

Los resultados confirman el funcionamiento esperado de los escenarios automatizados bajo las condiciones de prueba establecidas.

## 5. Alcance de los resultados

Las pruebas se ejecutaron localmente contra la aplicación web compilada y servida mediante Vite Preview.

Las respuestas de la API fueron simuladas mediante interceptación de solicitudes fetch en el navegador. Por esta razón, los resultados validan el comportamiento de la interfaz ante los datos de prueba, pero no demuestran la integración con el backend real, la autenticación contra el servidor publicado ni la persistencia de información.

## 6. Integración continua

Se agregó un trabajo de Selenium al flujo de integración continua de GitHub Actions. Su ejecución remota queda pendiente de validación después de integrar y publicar los cambios.

## 7. Evidencias

Las evidencias de ejecución fueron generadas automáticamente después de aprobar cada escenario y revisadas visualmente.

    docs/pruebas/web/evidencias/

Archivos generados y verificados:

- `CP-WEB-01-marcadores.png`: visualización de los cuatro marcadores.
- `CP-WEB-02-filtro-categoria.png`: filtrado por categoría.
- `CP-WEB-03-filtro-estado.png`: filtrado por estado.
- `CP-WEB-04-detalle-reporte.png`: detalle del reporte seleccionado.

Las cuatro capturas están almacenadas en el directorio indicado.
