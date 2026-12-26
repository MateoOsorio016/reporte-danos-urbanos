# Informe de resultados de pruebas móviles

## 1. Identificación

- Proyecto: Reporte de Daños Urbanos.
- Componente: Aplicación móvil Android.
- Suite: `co.edu.reportes.movil.FormatosTest`.
- Fecha de ejecución: 24 de diciembre de 2026.
- Tarea Gradle: `testDebugUnitTest`.
- Norma de referencia: ISO/IEC/IEEE 29119.

## 2. Objetivo

Registrar los resultados de la ejecución de las pruebas unitarias de la aplicación móvil, relacionándolos con los casos definidos y las evidencias conservadas.

## 3. Resumen de ejecución

| Indicador | Resultado |
|---|---:|
| Pruebas ejecutadas | 5 |
| Pruebas aprobadas | 5 |
| Pruebas fallidas | 0 |
| Errores | 0 |
| Pruebas omitidas | 0 |

Resultado general: SATISFACTORIO.

Gradle finalizó la tarea con el mensaje `BUILD SUCCESSFUL`.

## 4. Resultados por caso

| Caso | Descripción | Resultado |
|---|---|---|
| CP-MOVIL-01 | Formateo de coordenadas a seis decimales | APROBADO |
| CP-MOVIL-02 | Conservación del tamaño de imágenes pequeñas | APROBADO |
| CP-MOVIL-03 | Cálculo de reducción de imágenes grandes | APROBADO |
| CP-MOVIL-04 | Cálculo del muestreo para imágenes grandes | APROBADO |
| CP-MOVIL-05 | Posicionamiento de coordenadas en la cuadrícula del mapa | APROBADO |

Los resultados individuales coinciden con los valores esperados especificados en los casos de prueba.

## 5. Incidencias y observaciones

Durante la compilación se mostraron advertencias relacionadas con el uso de `Modifier.menuAnchor()` en `NuevoReporteScreen.kt`, indicando que el método utilizado está obsoleto y que existe una sobrecarga recomendada.

Estas advertencias no impidieron la compilación ni la ejecución de la tarea. Gradle finalizó correctamente y el reporte JUnit registró cero fallos y cero errores.

No se registraron fallos en los cinco casos ejecutados.

## 6. Evidencias

Las evidencias se encuentran en `docs/pruebas/movil/evidencias/`.

- `EV-MOVIL-01-FormatosTest.xml`: reporte XML de JUnit con cinco pruebas, cero fallidas, cero errores y cero omitidas.
- `EV-MOVIL-02-Ejecucion-Gradle.png`: captura de la terminal con el resultado satisfactorio de Gradle.

## 7. Limitaciones

Los resultados corresponden exclusivamente a las cinco pruebas unitarias automatizadas de `FormatosTest`.

Esta ejecución no demuestra por sí sola:

- El funcionamiento integral de las pantallas de la aplicación.
- La autenticación contra el servidor.
- La creación y consulta de reportes desde un dispositivo.
- El funcionamiento de la cámara y los permisos.
- La integración completa con los servicios de ubicación y mapas.

Estas funcionalidades requieren pruebas funcionales, de integración o en dispositivo, con sus respectivas evidencias.

## 8. Conclusión

La suite `FormatosTest` se ejecutó satisfactoriamente el 24 de diciembre de 2026. Los cinco casos definidos fueron aprobados, sin fallos, errores ni pruebas omitidas.

Los resultados se respaldan con el reporte XML de JUnit y la captura de ejecución de Gradle.

La documentación se elaboró tomando como referencia la estructura y los principios de ISO/IEC/IEEE 29119. Esto no constituye una certificación de conformidad con la norma ni una validación completa de la aplicación móvil.
