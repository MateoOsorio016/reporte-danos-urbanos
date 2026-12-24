# Especificación de casos de prueba web

## 1. Identificación

- Proyecto: Reporte de Daños Urbanos.
- Componente: Aplicación web.
- Suite automatizada: pruebas E2E de mapa.
- Archivo: `web/e2e/test_map.py`.
- Herramientas: Selenium WebDriver y pytest.
- Fecha de ejecución local: 24 de diciembre de 2026.

## 2. Casos de prueba

### CP-WEB-01: Visualización de marcadores de reportes

- Identificador automatizado: `test_shows_one_pin_per_report`.
- Objetivo: comprobar que el mapa muestre un marcador por cada reporte disponible.
- Datos de entrada: cuatro reportes simulados.
- Procedimiento:
  1. Abrir la aplicación web.
  2. Iniciar sesión con el usuario de prueba simulado.
  3. Esperar la carga de los reportes en el mapa.
  4. Contar los marcadores visibles.
  5. Verificar el contador de reportes.
- Resultados esperados:
  - Cuatro marcadores.
  - Contador con el texto `Reportes: 4`.
- Resultado obtenido: coincide con los valores esperados.
- Estado: APROBADO.

### CP-WEB-02: Filtrado de reportes por categoría

- Identificador automatizado: `test_filters_update_pins[filter-category-1-2]`.
- Objetivo: comprobar que el filtro por categoría actualice los marcadores y el contador.
- Datos de entrada:
  - Categoría seleccionada: identificador `1`.
  - Reportes simulados pertenecientes a esa categoría: dos.
- Procedimiento:
  1. Abrir la aplicación y esperar la carga de los reportes.
  2. Seleccionar la categoría con valor `1`.
  3. Esperar la actualización de los marcadores.
  4. Verificar la cantidad de marcadores y el contador.
- Resultados esperados:
  - Dos marcadores.
  - Contador con el texto `Reportes: 2`.
- Resultado obtenido: coincide con los valores esperados.
- Estado: APROBADO.

### CP-WEB-03: Filtrado de reportes por estado

- Identificador automatizado: `test_filters_update_pins[filter-status-RESUELTO-1]`.
- Objetivo: comprobar que el filtro por estado muestre únicamente los reportes que coincidan con el estado seleccionado.
- Datos de entrada:
  - Estado seleccionado: `RESUELTO`.
  - Reportes simulados con ese estado: uno.
- Procedimiento:
  1. Abrir la aplicación y esperar la carga de los reportes.
  2. Seleccionar el estado `RESUELTO`.
  3. Esperar la actualización de los marcadores.
  4. Verificar la cantidad de marcadores y el contador.
- Resultados esperados:
  - Un marcador.
  - Contador con el texto `Reportes: 1`.
- Resultado obtenido: coincide con los valores esperados.
- Estado: APROBADO.

### CP-WEB-04: Consulta del detalle de un reporte desde el mapa

- Identificador automatizado: `test_clicking_pin_opens_detail`.
- Objetivo: comprobar que seleccionar un marcador permita consultar el detalle del reporte correspondiente.
- Datos de entrada:
  - Reporte de identificador `3`.
  - Categoría: `Basura`.
  - Estado: `EN_PROCESO`.
  - Dirección: `Dirección de ejemplo 3`.
  - Descripción: `Acumulación de basura en la esquina`.
- Procedimiento:
  1. Abrir la aplicación y esperar la carga de los reportes.
  2. Localizar el marcador identificado como `Basura #3`.
  3. Seleccionar el marcador.
  4. Esperar la aparición del panel de detalle.
  5. Verificar el estado, la dirección y la descripción.
- Resultados esperados:
  - El panel de detalle se muestra.
  - Contiene el estado `En proceso`.
  - Contiene la dirección `Dirección de ejemplo 3`.
  - Contiene la descripción `Acumulación de basura en la esquina`.
- Resultado obtenido: coincide con los valores esperados.
- Estado: APROBADO.

## 3. Resumen de casos

| Identificador | Caso de prueba | Resultado |
|---|---|---|
| CP-WEB-01 | Visualización de marcadores | APROBADO |
| CP-WEB-02 | Filtrado por categoría | APROBADO |
| CP-WEB-03 | Filtrado por estado | APROBADO |
| CP-WEB-04 | Consulta del detalle desde el mapa | APROBADO |

## 4. Resultado global

- Casos especificados: 4.
- Casos ejecutados: 4.
- Casos aprobados: 4.
- Casos fallidos: 0.
- Casos omitidos: 0.

Los resultados corresponden a la ejecución local de la suite Selenium con respuestas API simuladas. No representan una validación de integración con el backend real.
