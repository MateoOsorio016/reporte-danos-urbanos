package co.edu.reportes.movil.ui.reportes

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import co.edu.reportes.movil.data.model.Reporte
import co.edu.reportes.movil.data.remote.RetrofitClient
import co.edu.reportes.movil.ui.mapa.MapaUbicacion
import co.edu.reportes.movil.ui.theme.Asfalto
import co.edu.reportes.movil.ui.theme.AsfaltoClaro
import co.edu.reportes.movil.ui.theme.ColorError
import co.edu.reportes.movil.ui.theme.Concreto
import co.edu.reportes.movil.ui.theme.Linea
import co.edu.reportes.movil.ui.theme.Senal
import co.edu.reportes.movil.ui.theme.Superficie
import co.edu.reportes.movil.ui.theme.TextoSecundario
import co.edu.reportes.movil.ui.theme.TextoSobreAsfalto
import co.edu.reportes.movil.ui.theme.Tinta
import co.edu.reportes.movil.ui.theme.colorEstado
import coil.compose.AsyncImage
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
        OffsetDateTime.parse(fecha).format(
            DateTimeFormatter.ofPattern("d 'de' MMMM, h:mm a", Locale.forLanguageTag("es-CO"))
        )
    } catch (e: Exception) {
        fecha
    }
}

private fun nombrePrioridad(prioridad: String): String = when (prioridad) {
    "BAJA" -> "baja"
    "ALTA" -> "alta"
    else -> "media"
}

@Composable
fun MisReportesScreen(
    reportes: List<Reporte>,
    nombre: String,
    esAdministrador: Boolean,
    totalReportes: Int,
    pagina: Int,
    totalPaginas: Int,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRefresh: () -> Unit,
    onPage: (Int) -> Unit,
    onLogout: () -> Unit,
    onNewReport: () -> Unit = {}
) {
    IconosClarosEnBarraDeEstado()

    val saludo = nombre.ifBlank { "de nuevo" }
    val resumen = when {
        isLoading && reportes.isEmpty() -> "Hola, $saludo."
        esAdministrador -> "Hola, $saludo. Hay ${textoCantidad(totalReportes)} en el sistema."
        else -> "Hola, $saludo. Has hecho ${textoCantidad(totalReportes)}."
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Concreto)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Encabezado(
                titulo = if (esAdministrador) "Todos los reportes" else "Mis reportes",
                resumen = resumen,
                cargando = isLoading,
                onRefresh = onRefresh,
                onLogout = onLogout
            )

            if (isLoading && reportes.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = Senal,
                    trackColor = Concreto
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                when {
                    isLoading && reportes.isEmpty() -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Asfalto, strokeWidth = 3.dp)
                    }

                    errorMessage != null && reportes.isEmpty() -> MensajeCentral(
                        texto = errorMessage,
                        boton = "Intentar de nuevo",
                        onClick = onRefresh
                    )

                    reportes.isEmpty() -> MensajeCentral(
                        texto = if (esAdministrador) {
                            "Todavía nadie ha reportado daños."
                        } else {
                            "Aún no has reportado ningún daño. Si ves un hueco, una luminaria apagada o un andén roto, repórtalo aquí."
                        },
                        boton = "Reportar un daño",
                        onClick = onNewReport
                    )

                    else -> LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (errorMessage != null) {
                            item {
                                Text(
                                    text = errorMessage,
                                    color = ColorError,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        items(reportes, key = { it.id }) { reporte ->
                            TarjetaReporte(reporte = reporte, mostrarCiudadano = esAdministrador)
                        }
                        if (totalPaginas > 1) {
                            item {
                                Paginador(
                                    pagina = pagina,
                                    totalPaginas = totalPaginas,
                                    cargando = isLoading,
                                    onPage = onPage
                                )
                            }
                        }
                    }
                }
            }
        }

        if (reportes.isNotEmpty()) {
            ExtendedFloatingActionButton(
                onClick = onNewReport,
                containerColor = Senal,
                contentColor = Tinta,
                shape = RoundedCornerShape(6.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
            ) {
                Text("Reportar un daño", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private fun textoCantidad(total: Int) = if (total == 1) "1 reporte" else "$total reportes"

@Composable
private fun IconosClarosEnBarraDeEstado() {
    val vista = LocalView.current
    if (vista.isInEditMode) return
    DisposableEffect(Unit) {
        val ventana = (vista.context as Activity).window
        val controlador = WindowCompat.getInsetsController(ventana, vista)
        val anterior = controlador.isAppearanceLightStatusBars
        controlador.isAppearanceLightStatusBars = false
        onDispose {
            controlador.isAppearanceLightStatusBars = anterior
        }
    }
}

@Composable
private fun Encabezado(
    titulo: String,
    resumen: String,
    cargando: Boolean,
    onRefresh: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Asfalto)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineMedium,
                color = Superficie,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRefresh, enabled = !cargando) {
                Text("Actualizar", color = TextoSobreAsfalto, style = MaterialTheme.typography.labelMedium)
            }
            TextButton(onClick = onLogout) {
                Text("Salir", color = Superficie, style = MaterialTheme.typography.labelMedium)
            }
        }
        Text(
            text = resumen,
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSobreAsfalto,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        LineaDeCarril(modifier = Modifier.padding(top = 18.dp))
    }
}

@Composable
private fun LineaDeCarril(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
    ) {
        val y = size.height / 2
        drawLine(
            color = Senal,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(22.dp.toPx(), 14.dp.toPx()))
        )
    }
}

@Composable
private fun TarjetaReporte(reporte: Reporte, mostrarCiudadano: Boolean) {
    val colorDelEstado = colorEstado(reporte.estado)
    val forma = RoundedCornerShape(6.dp)
    var verMapa by rememberSaveable(reporte.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(Superficie)
            .border(1.dp, Linea, forma)
            .drawBehind {
                drawRect(color = colorDelEstado, size = Size(5.dp.toPx(), size.height))
            }
            .padding(start = 21.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = reporte.categoria_nombre,
                style = MaterialTheme.typography.titleLarge,
                color = Tinta,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "N.º ${reporte.id}",
                style = MaterialTheme.typography.labelMedium,
                color = TextoSecundario,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(colorDelEstado, RoundedCornerShape(2.dp))
                )
                Text(
                    text = reporte.estado_display ?: reporte.estado,
                    style = MaterialTheme.typography.titleSmall,
                    color = colorDelEstado
                )
            }
            Text(
                text = "Prioridad ${nombrePrioridad(reporte.prioridad)}",
                style = MaterialTheme.typography.labelMedium,
                color = TextoSecundario
            )
        }

        Text(
            text = reporte.descripcion,
            style = MaterialTheme.typography.bodyMedium,
            color = Tinta,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        val fotoUrl = construirUrlFoto(reporte.foto)
        if (fotoUrl != null) {
            AsyncImage(
                model = fotoUrl,
                contentDescription = "Foto del reporte ${reporte.id}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Concreto)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (mostrarCiudadano) {
                Dato(titulo = "Reportado por", valor = reporte.ciudadano)
            }
            if (!reporte.direccion.isNullOrBlank()) {
                Dato(titulo = "Dirección", valor = reporte.direccion)
            }
            Dato(titulo = "Fecha", valor = formatearFecha(reporte.fecha_creacion))
        }

        val lat = reporte.latitud?.toDoubleOrNull()
        val lon = reporte.longitud?.toDoubleOrNull()
        if (lat != null && lon != null) {
            if (verMapa) {
                MapaUbicacion(lat, lon)
            }
            TextButton(
                onClick = { verMapa = !verMapa },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (verMapa) "Ocultar mapa" else "Ver en el mapa",
                    style = MaterialTheme.typography.labelLarge,
                    color = AsfaltoClaro
                )
            }
        }
    }
}

@Composable
private fun Dato(titulo: String, valor: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelMedium,
            color = TextoSecundario,
            modifier = Modifier.padding(top = 1.dp)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodySmall,
            color = Tinta,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun Paginador(pagina: Int, totalPaginas: Int, cargando: Boolean, onPage: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BotonPagina(texto = "Anterior", habilitado = pagina > 1 && !cargando) { onPage(pagina - 1) }
        Text(
            text = "Página $pagina de $totalPaginas",
            style = MaterialTheme.typography.labelMedium,
            color = TextoSecundario
        )
        BotonPagina(texto = "Siguiente", habilitado = pagina < totalPaginas && !cargando) { onPage(pagina + 1) }
    }
}

@Composable
private fun BotonPagina(texto: String, habilitado: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = habilitado,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, if (habilitado) AsfaltoClaro else Linea),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Tinta)
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun MensajeCentral(texto: String, boton: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyLarge,
            color = TextoSecundario,
            textAlign = TextAlign.Center
        )
        BotonPagina(texto = boton, habilitado = true, onClick = onClick)
    }
}
