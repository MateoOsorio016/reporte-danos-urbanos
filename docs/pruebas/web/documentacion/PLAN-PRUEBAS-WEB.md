# Plan de pruebas de la aplicación web

## 1. Identificación

- Proyecto: Reporte de Daños Urbanos.
- Componente: Aplicación web.
- Módulo: Visualización y consulta de reportes en el mapa.
- Suite automatizada: `web/e2e/test_map.py`.
- Herramientas: Selenium WebDriver y pytest.
- Norma de referencia: ISO/IEC/IEEE 29119.
- Fecha de ejecución local: 24 de diciembre de 2026.

## 2. Objetivo

Definir el alcance, los recursos, los criterios y la estrategia para verificar mediante pruebas automatizadas el comportamiento de la interfaz web relacionada con la visualización, filtrado y consulta de reportes en el mapa.

## 3. Alcance

La ejecución contempla cuatro escenarios automatizados, implementados mediante tres funciones de prueba en pytest. Una de ellas utiliza parametrización para cubrir dos escenarios:

- Visualización de un marcador por cada reporte recibido.
- Filtrado de reportes por categoría.
- Filtrado de reportes por estado.
- Apertura del detalle de un reporte al seleccionar su marcador.

Las pruebas utilizan Selenium para interactuar con la interfaz en un navegador Chrome.

Las respuestas de la API se simulan mediante la interceptación de `window.fetch` antes de cargar la aplicación. Por tanto, esta ejecución no valida la comunicación real con el backend, la persistencia de datos ni la autenticación contra el servidor publicado.

## 4. Elemento de prueba

Aplicación web del proyecto Reporte de Daños Urbanos.

Componentes relacionados con el alcance:

- Inicio de sesión como paso de preparación para acceder a la interfaz del mapa, utilizando respuestas simuladas.
- Visualización de reportes en el mapa.
- Filtros por categoría y estado.
- Consulta del detalle de un reporte.

Archivo de pruebas:

`web/e2e/test_map.py`

## 5. Estrategia de pruebas

Se emplean pruebas automatizadas de interfaz mediante Selenium WebDriver y pytest.

Las técnicas aplicadas incluyen:

- Verificación de elementos visibles.
- Comprobación de cantidades de marcadores.
- Selección de opciones en controles de filtrado.
- Validación de resultados después de aplicar filtros.
- Interacción con marcadores del mapa.
- Verificación del contenido del detalle seleccionado.

Se utilizan datos de prueba controlados y respuestas simuladas para obtener resultados reproducibles.

## 6. Entorno de pruebas

- Sistema operativo: Windows.
- Python: 3.14.7.
- Node.js: 24.20.0.
- npm: 11.19.0.
- Navegador: Google Chrome.
- Versión de Chrome verificada localmente: 159.0.8154.112.
- Automatización: Selenium 4.55.0.
- Ejecutor: pytest 9.2.0.
- Servidor de desarrollo compilado: Vite Preview.
- Dirección local predeterminada: `http://localhost:4173`.
- Aplicación ejecutada en modo headless durante las pruebas.

## 7. Criterios de entrada

- Código de la aplicación web disponible.
- Dependencias de la aplicación instaladas.
- Dependencias de Selenium y pytest instaladas.
- Aplicación web compilada.
- Servidor de vista previa disponible.
- Navegador Chrome instalado.

## 8. Criterios de salida y aceptación

La ejecución se considera satisfactoria cuando:

- Se recogen y ejecutan los cuatro escenarios automatizados.
- Los cuatro escenarios finalizan correctamente.
- No se presentan pruebas fallidas ni errores.
- Los resultados pueden reproducirse mediante pytest.

## 9. Riesgos y limitaciones

- Las respuestas de la API son simuladas y no representan una prueba de integración con el backend.
- Los datos utilizados son ficticios y están definidos dentro del archivo de pruebas.
- La ejecución local no demuestra por sí sola compatibilidad con todos los navegadores o dispositivos.
- La ejecución local no equivale a una validación del flujo de producción.
- La ejecución del job Selenium en GitHub Actions debe verificarse independientemente.

## 10. Evidencias asociadas

Directorio: `docs/pruebas/web/evidencias/`

Las cuatro capturas PNG correspondientes a los escenarios automatizados fueron generadas y verificadas. Se encuentran almacenadas en `docs/pruebas/web/evidencias/`.

## 11. Resultado de referencia

La ejecución local realizada el 24 de diciembre de 2026 registró cuatro escenarios aprobados, implementados mediante tres funciones de prueba, sin fallos.

El resultado se documenta en el informe de resultados correspondiente. La ejecución remota en CI queda pendiente de validación.
