# Procedimiento de ejecución de pruebas móviles

## 1. Objetivo

Establecer los pasos para ejecutar la suite de pruebas unitarias de la aplicación móvil Reporte de Daños Urbanos mediante Gradle.

## 2. Requisitos previos

- Tener el repositorio del proyecto disponible.
- Contar con un entorno compatible con el proyecto Android.
- Tener instalado un JDK compatible con la configuración de Gradle.
- Disponer de conexión a Internet si Gradle necesita descargar dependencias.
- Verificar que exista el archivo `FormatosTest.kt`.

## 3. Ubicación de las pruebas

Archivo fuente:

`movil/app/src/test/java/co/edu/reportes/movil/FormatosTest.kt`

Suite:

`co.edu.reportes.movil.FormatosTest`

## 4. Procedimiento

1. Abrir una terminal en la raíz del repositorio.
2. Ingresar al módulo móvil:

   `cd movil`

3. Ejecutar las pruebas unitarias:

   `./gradlew testDebugUnitTest`

4. Esperar a que Gradle finalice la compilación y la ejecución.
5. Verificar que la terminal muestre `BUILD SUCCESSFUL`.
6. Consultar el reporte XML generado por JUnit:

   `app/build/test-results/testDebugUnitTest/TEST-co.edu.reportes.movil.FormatosTest.xml`

7. Comprobar los atributos del elemento `testsuite`:
   - `tests`: cantidad de pruebas ejecutadas.
   - `failures`: cantidad de pruebas fallidas.
   - `errors`: cantidad de errores.
   - `skipped`: cantidad de pruebas omitidas.

## 5. Criterios para interpretar el resultado

La suite se considera aprobada cuando:

- El reporte identifica cinco pruebas ejecutadas.
- `failures` tiene valor `0`.
- `errors` tiene valor `0`.
- `skipped` tiene valor `0`.

`BUILD SUCCESSFUL` indica que la tarea de Gradle terminó correctamente. El reporte XML permite comprobar específicamente el resultado de la suite `FormatosTest`.

Las advertencias de compilación deben registrarse por separado y no confundirse con fallos de prueba.

## 6. Ubicación de los reportes

Gradle genera los resultados en:

`movil/app/build/test-results/testDebugUnitTest/`

El reporte específico de la suite es:

`TEST-co.edu.reportes.movil.FormatosTest.xml`

## 7. Conservación de evidencias

Copiar el reporte XML a:

`docs/pruebas/movil/evidencias/EV-MOVIL-01-FormatosTest.xml`

Conservar también una captura de la terminal donde se observe el resultado de Gradle:

`docs/pruebas/movil/evidencias/EV-MOVIL-02-Ejecucion-Gradle.png`

## 8. Resultado de referencia

Ejecución realizada el 24 de diciembre de 2026:

- Tarea: `testDebugUnitTest`.
- Suite: `FormatosTest`.
- Pruebas ejecutadas: 5.
- Aprobadas: 5.
- Fallidas: 0.
- Errores: 0.
- Omitidas: 0.
- Resultado de Gradle: `BUILD SUCCESSFUL`.

Este procedimiento permite reproducir la ejecución y comprobar los resultados mediante los reportes generados.
