# Especificación de casos de prueba móviles

## 1. Identificación

- Proyecto: Reporte de Daños Urbanos.
- Componente: Aplicación móvil Android.
- Suite automatizada: `FormatosTest`.
- Archivo de pruebas: `movil/app/src/test/java/co/edu/reportes/movil/FormatosTest.kt`.
- Fecha de ejecución: 24 de diciembre de 2026.

## 2. Casos de prueba

### CP-MOVIL-01: Formateo de coordenadas geográficas

- Identificador automatizado: `redondeaLasCoordenadasASeisDecimales`.
- Objetivo: comprobar que las coordenadas se representen con seis posiciones decimales.
- Datos de entrada:
  - `6.2442031234`
  - `-75.5812119`
  - `0.0`
- Procedimiento:
  1. Enviar cada valor a la función de formateo.
  2. Comparar el resultado con la cadena esperada.
- Resultados esperados:
  - `6.244203`
  - `-75.581212`
  - `0.000000`
- Resultado obtenido: coincide con los tres valores esperados.
- Estado: APROBADO.

### CP-MOVIL-02: Conservación de imágenes pequeñas

- Identificador automatizado: `noAgrandaLasFotosPequenas`.
- Objetivo: verificar que las imágenes que no superan el tamaño máximo no sean ampliadas.
- Datos de entrada:
  - Imagen de 800 × 600 píxeles.
  - Imagen de 1600 × 1200 píxeles.
- Procedimiento:
  1. Calcular el factor de escala para cada dimensión.
  2. Comparar el factor obtenido con el esperado.
- Resultados esperados:
  - Para 800 × 600: factor `1.0`.
  - Para 1600 × 1200: factor `1.0`.
- Resultado obtenido: ambos factores coinciden con `1.0`.
- Estado: APROBADO.

### CP-MOVIL-03: Reducción de imágenes grandes

- Identificador automatizado: `reduceLasFotosGrandesAlLadoMaximo`.
- Objetivo: comprobar el cálculo del factor de reducción para imágenes que superan el lado máximo permitido.
- Datos de entrada:
  - Imagen de 3200 × 2400 píxeles.
  - Imagen de 1000 × 4000 píxeles.
- Procedimiento:
  1. Calcular el factor de escala para cada imagen.
  2. Comparar el resultado con el factor esperado.
- Resultados esperados:
  - Para 3200 × 2400: factor `0.5`.
  - Para 1000 × 4000: factor `0.4`.
- Resultado obtenido: ambos factores coinciden con los valores esperados, dentro de la tolerancia definida en las aserciones.
- Estado: APROBADO.

### CP-MOVIL-04: Muestreo para lectura de imágenes grandes

- Identificador automatizado: `calculaElMuestreoParaLeerFotosGrandes`.
- Objetivo: verificar el cálculo del factor de muestreo requerido para leer imágenes de diferentes dimensiones.
- Datos de entrada:
  - 1200 × 900 píxeles.
  - 4000 × 3000 píxeles.
  - 8000 × 6000 píxeles.
- Procedimiento:
  1. Calcular el factor de muestreo para cada dimensión.
  2. Comparar cada resultado con el valor esperado.
- Resultados esperados:
  - 1200 × 900: muestreo `1`.
  - 4000 × 3000: muestreo `2`.
  - 8000 × 6000: muestreo `4`.
- Resultado obtenido: los tres valores coinciden con los esperados.
- Estado: APROBADO.

### CP-MOVIL-05: Posicionamiento de coordenadas en la cuadrícula del mapa

- Identificador automatizado: `ubicaLasCoordenadasEnLaCuadriculaDelMapa`.
- Objetivo: verificar la conversión de coordenadas geográficas a posiciones de la cuadrícula del mapa.
- Datos de entrada:
  - Latitud `0.0`, longitud `0.0`, nivel de zoom `1`.
  - Latitud `6.2442`, longitud `-75.5812`, nivel de zoom `17`.
- Procedimiento:
  1. Enviar las coordenadas y el nivel de zoom a la función de posicionamiento.
  2. Obtener las posiciones X e Y.
  3. Compararlas con los valores esperados.
- Resultados esperados:
  - Para `(0.0, 0.0)` con zoom `1`: X = `1.0`, Y = `1.0`.
  - Para `(6.2442, -75.5812)` con zoom `17`: X = `38017`, Y = `63258`, considerando la conversión a entero usada por la prueba.
- Resultado obtenido: todas las posiciones coinciden con los valores esperados.
- Estado: APROBADO.

## 3. Resumen de casos

| Identificador | Caso de prueba | Resultado |
|---|---|---|
| CP-MOVIL-01 | Formateo de coordenadas | APROBADO |
| CP-MOVIL-02 | Conservación de imágenes pequeñas | APROBADO |
| CP-MOVIL-03 | Reducción de imágenes grandes | APROBADO |
| CP-MOVIL-04 | Muestreo de imágenes grandes | APROBADO |
| CP-MOVIL-05 | Posicionamiento en cuadrícula del mapa | APROBADO |

## 4. Resultado global

- Casos especificados: 5.
- Casos ejecutados: 5.
- Casos aprobados: 5.
- Casos fallidos: 0.
- Casos omitidos: 0.

Los resultados se respaldan con el reporte JUnit `EV-MOVIL-01-FormatosTest.xml`, ubicado en el directorio de evidencias.

Esta especificación documenta los casos automatizados existentes. No implica que se hayan ejecutado pruebas adicionales de interfaz, integración o aceptación.
