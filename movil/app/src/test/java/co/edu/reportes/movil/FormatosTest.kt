package co.edu.reportes.movil

import co.edu.reportes.movil.data.util.escalaParaLadoMaximo
import co.edu.reportes.movil.data.util.formatearCoordenada
import co.edu.reportes.movil.data.util.muestreoParaLadoMaximo
import co.edu.reportes.movil.data.util.posicionEnMapa
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatosTest {

    @Test
    fun redondeaLasCoordenadasASeisDecimales() {
        assertEquals("6.244203", formatearCoordenada(6.2442031234))
        assertEquals("-75.581212", formatearCoordenada(-75.5812119))
        assertEquals("0.000000", formatearCoordenada(0.0))
    }

    @Test
    fun noAgrandaLasFotosPequenas() {
        assertEquals(1f, escalaParaLadoMaximo(800, 600), 0f)
        assertEquals(1f, escalaParaLadoMaximo(1600, 1200), 0f)
    }

    @Test
    fun reduceLasFotosGrandesAlLadoMaximo() {
        assertEquals(0.5f, escalaParaLadoMaximo(3200, 2400), 0.0001f)
        assertEquals(0.4f, escalaParaLadoMaximo(1000, 4000), 0.0001f)
    }

    @Test
    fun calculaElMuestreoParaLeerFotosGrandes() {
        assertEquals(1, muestreoParaLadoMaximo(1200, 900))
        assertEquals(2, muestreoParaLadoMaximo(4000, 3000))
        assertEquals(4, muestreoParaLadoMaximo(8000, 6000))
    }

    @Test
    fun ubicaLasCoordenadasEnLaCuadriculaDelMapa() {
        val (x, y) = posicionEnMapa(0.0, 0.0, 1)
        assertEquals(1.0, x, 0.0001)
        assertEquals(1.0, y, 0.0001)

        val (xMedellin, yMedellin) = posicionEnMapa(6.2442, -75.5812, 17)
        assertEquals(38017, xMedellin.toInt())
        assertEquals(63258, yMedellin.toInt())
    }
}
