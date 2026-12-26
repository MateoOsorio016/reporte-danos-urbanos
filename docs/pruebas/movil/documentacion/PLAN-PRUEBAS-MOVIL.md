# Plan de pruebas de la aplicación móvil

## 1. Identificación

- Proyecto: Reporte de Daños Urbanos.
- Componente: Aplicación móvil Android.
- Módulo: `movil/app`.
- Paquete: `co.edu.reportes.movil`.
- Norma de referencia: ISO/IEC/IEEE 29119.
- Tipo de pruebas documentadas: pruebas unitarias automatizadas.
- Fecha de ejecución: 24 de diciembre de 2026.

## 2. Objetivo

Definir el alcance, los recursos, los criterios y la estrategia para verificar mediante pruebas unitarias el comportamiento de funciones auxiliares utilizadas por la aplicación móvil.

## 3. Alcance

Esta ejecución contempla las cinco pruebas unitarias implementadas en `FormatosTest.kt`, ubicado en:

`movil/app/src/test/java/co/edu/reportes/movil/FormatosTest.kt`

Se verifican los siguientes comportamientos:

- Formateo de coordenadas geográficas a seis decimales.
- Conservación del tamaño de imágenes pequeñas.
- Cálculo de la escala para reducir imágenes grandes a un máximo de 1600 píxeles.
- Cálculo del muestreo para la lectura de imágenes grandes.
- Conversión de coordenadas geográficas a posiciones dentro de la cuadrícula del mapa.

Este alcance no representa una validación integral de todas las pantallas, servicios, conexiones con la API ni flujos funcionales de la aplicación.

## 4. Elemento de prueba

Aplicación móvil Android desarrollada en Kotlin y Jetpack Compose.

Componentes relacionados con el alcance:

- `data/util/Formatos.kt`
- `data/util/Imagenes.kt`
- `ui/mapa/MapaUbicacion.kt`

## 5. Estrategia de pruebas

Se emplean pruebas unitarias automatizadas con JUnit, mediante el ejecutor de pruebas de Gradle.

Las técnicas aplicadas incluyen:

- Pruebas de valores específicos y límites.
- Verificación de resultados esperados.
- Comprobación de equivalencias entre entradas y resultados.
- Validación de cálculos de escala, muestreo y coordenadas.

## 6. Entorno de pruebas

- Sistema operativo: Windows.
- Proyecto ejecutado mediante Gradle Wrapper.
- Lenguaje de programación: Kotlin.
- Framework de interfaz: Jetpack Compose.
- Tarea ejecutada: `testDebugUnitTest`.
- Suite: `co.edu.reportes.movil.FormatosTest`.

## 7. Criterios de entrada

- Código de las pruebas unitarias disponible.
- Dependencias del proyecto resueltas.
- Entorno de desarrollo preparado para ejecutar Gradle.

## 8. Criterios de salida y aceptación

La ejecución se considera satisfactoria cuando:

- Se ejecutan los cinco casos definidos.
- No se presentan pruebas fallidas.
- No se presentan errores.
- El reporte XML de JUnit registra los resultados.
- Se conserva evidencia de la ejecución.

## 9. Riesgos y limitaciones

- Las pruebas unitarias no sustituyen las pruebas funcionales en un dispositivo Android.
- No se evalúa en esta ejecución el comportamiento de la API publicada ni la conectividad.
- Las advertencias de compilación deben distinguirse de los errores: una advertencia no implica por sí sola que una prueba haya fallado.
- Los resultados documentados corresponden exclusivamente a la ejecución registrada el 24 de diciembre de 2026.

## 10. Evidencias asociadas

Directorio: `docs/pruebas/movil/evidencias/`

- `EV-MOVIL-01-FormatosTest.xml`: reporte JUnit con cinco pruebas, cero fallidas, cero errores y cero omitidas.
- `EV-MOVIL-02-Ejecucion-Gradle.png`: captura del resultado de ejecución de Gradle.

## 11. Resultado de la ejecución

Estado: satisfactorio.

- Pruebas ejecutadas: 5.
- Pruebas aprobadas: 5.
- Pruebas fallidas: 0.
- Errores: 0.
- Pruebas omitidas: 0.

Este plan documenta el alcance de las pruebas unitarias realizadas y sirve como base para la especificación de casos, el procedimiento y el informe de resultados.
