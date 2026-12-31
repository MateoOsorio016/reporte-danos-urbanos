# Reporte métrico

Valores medidos al cierre del proyecto. El detalle y su análisis están en la sección 2.4 de `docs/Proyecto.pdf`.

## Proyecto

| Indicador | Valor |
|---|---|
| Plazo de corrección de defectos | Los defectos de la API y de la app móvil se cerraron el mismo día de su detección |
| Ejecuciones del pipeline de CI | Exitosas en main y develop. Duración por job: API 36 s, web 17 s, escritorio 19 s, Selenium 51 s, SonarQube Cloud 2 min 37 s |

## Proceso

| Indicador | Valor |
|---|---|
| Defectos registrados | 44, todos cerrados (`docs/pruebas/Registro_defectos_API.docx`) |
| Defectos por fase | 21 antes de las pruebas, 1 por pruebas automatizadas, 8 por SonarQube, 5 en integración del equipo, 1 en revisión del código móvil, 5 en pruebas en celular y 3 en producción |
| Defectos por severidad | 21 altos, 20 medios y 3 bajos |
| Pruebas | API: 84 (100 % de cobertura, 402 sentencias). Web: 29 en Vitest (95 % de líneas) y 4 escenarios E2E con Selenium. Escritorio: 30 en JUnit. Móvil: 5 en JUnit. Postman: 27 solicitudes contra la API publicada |

## Producto

| Indicador | Valor |
|---|---|
| Quality Gate de SonarQube Cloud (main) | Aprobado |
| Seguridad, confiabilidad y mantenibilidad | A, A y A |
| Cobertura total | 90 % |
| Duplicación de código | 0 % |
| Densidad de defectos de la API | 29 defectos en 402 sentencias, unos 7,2 por cada 100 |
| Avisos de análisis estático | flake8: de 46 a 0. oxlint: 0 |

Las capturas de SonarQube Cloud están en las figuras 9 y 10 del documento.
