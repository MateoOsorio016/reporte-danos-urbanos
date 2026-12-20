package co.edu.reportes.movil

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import co.edu.reportes.movil.data.model.Categoria
import co.edu.reportes.movil.data.model.CrearReporteRequest
import co.edu.reportes.movil.data.model.Reporte
import co.edu.reportes.movil.data.repository.AuthRepository
import co.edu.reportes.movil.data.repository.CategoriaRepository
import co.edu.reportes.movil.data.repository.CrearReporteRepository
import co.edu.reportes.movil.data.repository.ReporteRepository
import co.edu.reportes.movil.data.repository.SesionRepository
import co.edu.reportes.movil.data.repository.SesionVencidaException
import co.edu.reportes.movil.data.util.TAMANO_MAXIMO_FOTO
import co.edu.reportes.movil.data.util.comprimirImagen
import co.edu.reportes.movil.ui.login.LoginScreen
import co.edu.reportes.movil.ui.reportes.MisReportesScreen
import co.edu.reportes.movil.ui.reportes.NuevoReporteScreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException

@Composable
fun ReporteApp() {

    val context = LocalContext.current
    val authRepository = remember { AuthRepository() }
    val reporteRepository = remember { ReporteRepository() }
    val categoriaRepository = remember { CategoriaRepository() }
    val crearReporteRepository = remember { CrearReporteRepository() }
    val sesion = remember { SesionRepository(context) }
    val scope = rememberCoroutineScope()

    var token by remember { mutableStateOf(sesion.access) }
    var reportes by remember { mutableStateOf(emptyList<Reporte>()) }
    var pagina by remember { mutableIntStateOf(1) }
    var totalPaginas by remember { mutableIntStateOf(1) }
    var totalReportes by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var categorias by remember { mutableStateOf(emptyList<Categoria>()) }
    var mostrarNuevoReporte by remember { mutableStateOf(false) }

    fun cerrarSesion() {
        sesion.cerrar()
        token = null
        reportes = emptyList()
        pagina = 1
        totalPaginas = 1
        mostrarNuevoReporte = false
        errorMessage = null
    }

    fun manejarError(e: Exception, accion: String) {
        if (e is CancellationException) throw e
        errorMessage = when (e) {
            is SesionVencidaException -> {
                cerrarSesion()
                "Tu sesión venció. Inicia sesión de nuevo."
            }
            is HttpException -> when (e.code()) {
                400 -> "Los datos no son válidos. Revisa la descripción, la foto y la ubicación."
                403 -> "No tienes permiso para $accion."
                413 -> "La fotografía supera el tamaño permitido."
                in 500..599 -> "El servidor tuvo un problema. Intenta más tarde."
                else -> "Error al $accion: ${e.code()}"
            }
            is IOException -> "No fue posible conectar con el servidor. Revisa tu conexión."
            is IllegalArgumentException -> e.message ?: "Los datos no son válidos."
            else -> "Ocurrió un error inesperado al $accion."
        }
    }

    suspend fun <T> conSesion(peticion: suspend (String) -> T): T {
        val actual = token ?: throw SesionVencidaException()
        return try {
            peticion(actual)
        } catch (e: HttpException) {
            if (e.code() != 401) throw e
            val nuevo = sesion.renovarToken() ?: throw SesionVencidaException()
            token = nuevo
            peticion(nuevo)
        }
    }

    suspend fun cargarReportes(numero: Int) {
        isLoading = true
        errorMessage = null
        try {
            val respuesta = conSesion { reporteRepository.obtenerReportes(it, numero, sesion.esAdministrador) }
            reportes = respuesta.results
            pagina = respuesta.pagina
            totalPaginas = respuesta.total_paginas
            totalReportes = respuesta.count
        } catch (e: Exception) {
            manejarError(e, "consultar tus reportes")
        } finally {
            isLoading = false
        }
    }

    BackHandler(enabled = token != null && mostrarNuevoReporte) {
        mostrarNuevoReporte = false
        errorMessage = null
    }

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
                            val respuesta = authRepository.login(username, password)
                            sesion.guardar(respuesta)
                            token = respuesta.access
                        } catch (e: HttpException) {
                            errorMessage = when (e.code()) {
                                401 -> "Usuario, correo o contraseña incorrectos."
                                else -> "Error del servidor: ${e.code()}"
                            }
                        } catch (e: Exception) {
                            manejarError(e, "iniciar sesión")
                        } finally {
                            isLoading = false
                        }
                    }
                }
            )

        } else {

            LaunchedEffect(Unit) {
                cargarReportes(1)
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
                                val bytes = withContext(Dispatchers.IO) {
                                    comprimirImagen(context, fotoUri)
                                } ?: throw IllegalArgumentException("No se pudo leer la fotografía. Elige otra.")

                                if (bytes.size > TAMANO_MAXIMO_FOTO) {
                                    throw IllegalArgumentException("La fotografía supera el tamaño máximo de 5 MB.")
                                }

                                val fotoPart = MultipartBody.Part.createFormData(
                                    "foto",
                                    "reporte.jpg",
                                    bytes.toRequestBody("image/jpeg".toMediaType())
                                )

                                val request = CrearReporteRequest(
                                    categoria = categoriaId,
                                    descripcion = descripcion,
                                    latitud = latitud,
                                    longitud = longitud
                                )

                                conSesion { crearReporteRepository.crearReporte(it, request, fotoPart) }
                                mostrarNuevoReporte = false
                                cargarReportes(1)
                            } catch (e: Exception) {
                                manejarError(e, "crear el reporte")
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                )

            } else {

                MisReportesScreen(
                    reportes = reportes,
                    nombre = sesion.nombre,
                    esAdministrador = sesion.esAdministrador,
                    totalReportes = totalReportes,
                    pagina = pagina,
                    totalPaginas = totalPaginas,
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    onRefresh = { scope.launch { cargarReportes(pagina) } },
                    onPage = { numero -> scope.launch { cargarReportes(numero) } },
                    onLogout = { cerrarSesion() },
                    onNewReport = {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            try {
                                categorias = conSesion { categoriaRepository.obtenerCategorias(it) }
                                mostrarNuevoReporte = true
                            } catch (e: Exception) {
                                manejarError(e, "consultar las categorías")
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
