package co.edu.reportes.movil.data.util

import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.tan

const val LADO_MAXIMO_FOTO = 1600
const val TAMANO_MAXIMO_FOTO = 5 * 1024 * 1024

fun formatearCoordenada(valor: Double): String =
    String.format(Locale.US, "%.6f", valor)

fun escalaParaLadoMaximo(ancho: Int, alto: Int, ladoMaximo: Int = LADO_MAXIMO_FOTO): Float {
    val mayor = maxOf(ancho, alto)
    if (mayor <= 0 || mayor <= ladoMaximo) return 1f
    return ladoMaximo.toFloat() / mayor
}

fun muestreoParaLadoMaximo(ancho: Int, alto: Int, ladoMaximo: Int = LADO_MAXIMO_FOTO): Int {
    var muestra = 1
    while (maxOf(ancho, alto) / (muestra * 2) >= ladoMaximo) {
        muestra *= 2
    }
    return muestra
}

fun posicionEnMapa(latitud: Double, longitud: Double, zoom: Int): Pair<Double, Double> {
    val cuadros = (1 shl zoom).toDouble()
    val x = (longitud + 180.0) / 360.0 * cuadros
    val latitudRad = latitud * PI / 180.0
    val y = (1.0 - ln(tan(latitudRad) + 1.0 / cos(latitudRad)) / PI) / 2.0 * cuadros
    return x to y
}
