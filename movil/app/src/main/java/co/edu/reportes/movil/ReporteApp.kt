package co.edu.reportes.movil

import androidx.compose.runtime.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import co.edu.reportes.movil.data.repository.AuthRepository
import co.edu.reportes.movil.data.repository.ReporteRepository
import co.edu.reportes.movil.ui.login.LoginScreen
import co.edu.reportes.movil.ui.reportes.MisReportesScreen
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import co.edu.reportes.movil.data.model.Categoria
import co.edu.reportes.movil.data.repository.CategoriaRepository
import co.edu.reportes.movil.ui.reportes.NuevoReporteScreen
import androidx.activity.compose.BackHandler
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import co.edu.reportes.movil.data.model.CrearReporteRequest
import co.edu.reportes.movil.data.repository.CrearReporteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

@Composable
fun ReporteApp() {

    val authRepository = remember { AuthRepository() }
    val reporteRepository = remember { ReporteRepository() }
    val scope = rememberCoroutineScope()
    val categoriaRepository = remember { CategoriaRepository() }
    val crearReporteRepository = remember { CrearReporteRepository() }
    val context = LocalContext.current

    var token by remember { mutableStateOf<String?>(null) }
    var reportes by remember { mutableStateOf(emptyList<co.edu.reportes.movil.data.model.Reporte>()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var categorias by remember { mutableStateOf(emptyList<Categoria>()) }
    var mostrarNuevoReporte by remember { mutableStateOf(false) }


    BackHandler(
        enabled = token != null && mostrarNuevoReporte
    ) {
        mostrarNuevoReporte = false
        errorMessage = null
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {

            if (token == null) {

                LoginScreen(
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    onLogin = { username, password ->

                        scope.launch {
                            isLoading = true
                            errorMessage = null

                            try {
                                val respuesta = authRepository.login(
                                    username,
                                    password
                                )

                                token = respuesta.access

                            } catch (e: HttpException) {
                                errorMessage = when (e.code()) {
                                    401 -> "Usuario o contraseña incorrectos."
                                    else -> "Error del servidor: ${e.code()}"
                                }
                            } catch (e: IOException) {
                                errorMessage = "No fue posible conectar con el servidor."
                            } catch (e: Exception) {
                                errorMessage = "Ocurrió un error inesperado."
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                )

            } else {

                LaunchedEffect(token) {
                    isLoading = true
                    errorMessage = null

                    try {
                        val respuesta = reporteRepository.obtenerMisReportes(
                            token!!
                        )

                        reportes = respuesta.results

                    } catch (e: HttpException) {
                        errorMessage = "Error al consultar reportes: ${e.code()}"
                    } catch (e: IOException) {
                        errorMessage = "No fue posible conectar con el servidor."
                    } catch (e: Exception) {
                        errorMessage = "Ocurrió un error inesperado."
                    } finally {
                        isLoading = false
                    }
                }

                if (mostrarNuevoReporte) {

                    NuevoReporteScreen(
                        categorias = categorias,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onBack = {
                            mostrarNuevoReporte = false
                            errorMessage = null
                        },
                        onSubmit = { categoriaId, descripcion, fotoUri, latitud, longitud ->

                            scope.launch {
                                isLoading = true
                                errorMessage = null

                                try {
                                    // Identificar el formato de la fotografía.
                                    val mimeType = context.contentResolver.getType(fotoUri)
                                        ?: throw IllegalArgumentException(
                                            "No se pudo identificar el formato de la fotografía."
                                        )

                                    if (mimeType != "image/jpeg" && mimeType != "image/png") {
                                        throw IllegalArgumentException(
                                            "La fotografía debe estar en formato JPG o PNG."
                                        )
                                    }

                                    // Leer la fotografía.
                                    val bytes = withContext(Dispatchers.IO) {
                                        context.contentResolver.openInputStream(fotoUri)?.use {
                                            it.readBytes()
                                        } ?: throw IOException("No se pudo leer la fotografía.")
                                    }

                                    if (bytes.size > 5 * 1024 * 1024) {
                                        throw IllegalArgumentException(
                                            "La fotografía supera el tamaño máximo de 5 MB."
                                        )
                                    }

                                    // Preparar la fotografía para enviarla al backend.
                                    val extension = if (mimeType == "image/png") "png" else "jpg"

                                    val requestBody = bytes.toRequestBody(
                                        mimeType.toMediaType()
                                    )

                                    val fotoPart = MultipartBody.Part.createFormData(
                                        "foto",
                                        "reporte.$extension",
                                        requestBody
                                    )

                                    // Construir la solicitud del reporte.
                                    val request = CrearReporteRequest(
                                        categoria = categoriaId,
                                        descripcion = descripcion,
                                        latitud = latitud,
                                        longitud = longitud
                                    )

                                    // Enviar el reporte al backend.
                                    crearReporteRepository.crearReporte(
                                        token = token!!,
                                        request = request,
                                        foto = fotoPart
                                    )

                                    // Actualizar la lista de reportes.
                                    val respuesta = reporteRepository.obtenerMisReportes(token!!)
                                    reportes = respuesta.results

                                    // Volver a Mis reportes.
                                    mostrarNuevoReporte = false
                                    errorMessage = null

                                } catch (e: HttpException) {
                                    errorMessage = when (e.code()) {
                                        400 -> "Los datos del reporte no son válidos."
                                        401 -> "La sesión expiró. Inicia sesión nuevamente."
                                        413 -> "La fotografía supera el tamaño permitido."
                                        else -> "Error al crear el reporte: ${e.code()}"
                                    }

                                } catch (e: IOException) {
                                    errorMessage = "No fue posible conectar con el servidor o leer la fotografía."

                                } catch (e: IllegalArgumentException) {
                                    errorMessage = e.message ?: "Los datos del reporte no son válidos."

                                } catch (e: Exception) {
                                    errorMessage = "Ocurrió un error inesperado al crear el reporte."

                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    )

                } else {

                    MisReportesScreen(
                        reportes = reportes,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onRefresh = {
                            scope.launch {
                                isLoading = true
                                errorMessage = null
                                try {
                                    val respuesta = reporteRepository.obtenerMisReportes(token!!)
                                    reportes = respuesta.results
                                } catch (e: HttpException) {
                                    errorMessage = "Error al consultar reportes: ${e.code()}"
                                } catch (e: IOException) {
                                    errorMessage = "No fue posible conectar con el servidor."
                                } catch (e: Exception) {
                                    errorMessage = "Ocurrió un error inesperado."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onNewReport = {
                            scope.launch {
                                isLoading = true
                                errorMessage = null
                                try {
                                    categorias = categoriaRepository.obtenerCategorias(token!!)
                                    mostrarNuevoReporte = true
                                } catch (e: HttpException) {
                                    errorMessage = "Error al consultar categorías: ${e.code()}"
                                } catch (e: IOException) {
                                    errorMessage = "No fue posible conectar con el servidor."
                                } catch (e: Exception) {
                                    errorMessage = "No fue posible cargar las categorías."
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}