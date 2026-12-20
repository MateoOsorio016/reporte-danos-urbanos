package co.edu.reportes.movil.ui.mapa

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import co.edu.reportes.movil.data.util.formatearCoordenada
import co.edu.reportes.movil.data.util.posicionEnMapa
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlin.math.floor

private const val ZOOM = 17
private const val LADO_CUADRO = 256.0
private const val AGENTE = "ReporteDanosUrbanos/1.0 (proyecto academico)"

@Composable
fun MapaUbicacion(latitud: Double, longitud: Double, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val abrirEnlace = LocalUriHandler.current
    val (xMundo, yMundo) = posicionEnMapa(latitud, longitud, ZOOM)
    val cuadros = 1 shl ZOOM

    Column(modifier) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFE5E3DF))
        ) {
            val ancho = maxWidth.value.toDouble()
            val alto = maxHeight.value.toDouble()
            val origenX = xMundo * LADO_CUADRO - ancho / 2
            val origenY = yMundo * LADO_CUADRO - alto / 2
            val desdeX = floor(origenX / LADO_CUADRO).toInt()
            val hastaX = floor((origenX + ancho) / LADO_CUADRO).toInt()
            val desdeY = floor(origenY / LADO_CUADRO).toInt()
            val hastaY = floor((origenY + alto) / LADO_CUADRO).toInt()

            for (x in desdeX..hastaX) {
                for (y in desdeY..hastaY) {
                    if (y !in 0 until cuadros) continue
                    val columna = ((x % cuadros) + cuadros) % cuadros
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data("https://tile.openstreetmap.org/$ZOOM/$columna/$y.png")
                            .addHeader("User-Agent", AGENTE)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier
                            .offset(x = (x * LADO_CUADRO - origenX).dp, y = (y * LADO_CUADRO - origenY).dp)
                            .size(LADO_CUADRO.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(22.dp)
                    .border(3.dp, Color.White, CircleShape)
                    .padding(3.dp)
                    .background(Color(0xFFC62828), CircleShape)
            )

            Text(
                text = "© OpenStreetMap",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(Color.White.copy(alpha = 0.8f))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        TextButton(
            onClick = {
                val lat = formatearCoordenada(latitud)
                val lon = formatearCoordenada(longitud)
                abrirEnlace.openUri("https://www.openstreetmap.org/?mlat=$lat&mlon=$lon#map=18/$lat/$lon")
            }
        ) {
            Text("Abrir en la app de mapas")
        }
    }
}
