package co.edu.reportes.movil.ui.reportes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import co.edu.reportes.movil.data.model.Reporte
import co.edu.reportes.movil.data.remote.RetrofitClient
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun construirUrlFoto(foto: String?): String? {
    val ruta = foto?.trim()?.takeIf { it.isNotEmpty() } ?: return null

    return if (ruta.startsWith("http://") || ruta.startsWith("https://")) {
        ruta
    } else {
        RetrofitClient.SERVER_BASE_URL + ruta.trimStart('/')
    }
}

private fun formatearFecha(fecha: String): String {
    return try {
        val fechaHora = OffsetDateTime.parse(fecha)

        fechaHora.format(
            DateTimeFormatter.ofPattern(
                "dd/MM/yyyy - HH:mm",
                Locale.forLanguageTag("es-CO")
            )
        )
    } catch (e: Exception) {
        fecha
    }
}

@Composable
fun MisReportesScreen(
    reportes: List<Reporte>,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRefresh: () -> Unit,
    onNewReport: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Mis reportes",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(
            onClick = onNewReport,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            Text("Nuevo reporte")
        }

        Button(
            onClick = onRefresh,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Text("Actualizar mis reportes")
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        } else if (reportes.isEmpty()) {
            Text("Todavía no tienes reportes registrados.")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reportes) { reporte ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Reporte #${reporte.id}",
                                style = MaterialTheme.typography.titleLarge
                            )

                            val fotoUrl = construirUrlFoto(reporte.foto)

                            if (fotoUrl != null) {
                                AsyncImage(
                                    model = fotoUrl,
                                    contentDescription = "Fotografía del reporte ${reporte.id}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = "Sin fotografía disponible",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Text("Categoría: ${reporte.categoria_nombre}")
                            Text("Estado: ${reporte.estado_display ?: reporte.estado}")
                            Text("Prioridad: ${reporte.prioridad}")

                            Text(
                                text = "Descripción",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(reporte.descripcion)

                            if (!reporte.direccion.isNullOrBlank()) {
                                Text("Dirección: ${reporte.direccion}")
                            }

                            if (!reporte.latitud.isNullOrBlank() &&
                                !reporte.longitud.isNullOrBlank()
                            ) {
                                Text(
                                    "Coordenadas: ${reporte.latitud}, ${reporte.longitud}"
                                )
                            }

                            Text(
                                text = "Fecha: ${formatearFecha(reporte.fecha_creacion)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}