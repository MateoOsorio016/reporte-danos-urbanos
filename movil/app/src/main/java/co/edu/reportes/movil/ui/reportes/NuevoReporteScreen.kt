package co.edu.reportes.movil.ui.reportes

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import co.edu.reportes.movil.data.model.Categoria
import co.edu.reportes.movil.data.util.crearUriFoto
import co.edu.reportes.movil.data.util.formatearCoordenada
import co.edu.reportes.movil.ui.mapa.MapaUbicacion
import co.edu.reportes.movil.data.util.leerImagen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.Manifest

import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import co.edu.reportes.movil.data.repository.UbicacionRepository
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoReporteScreen(
    categorias: List<Categoria>,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onBack: () -> Unit,
    onSubmit: (
        categoriaId: Int,
        descripcion: String,
        fotoUri: Uri,
        latitud: Double,
        longitud: Double
    ) -> Unit) {
    val context = LocalContext.current

    val scope = rememberCoroutineScope()
    val ubicacionRepository = remember {
        UbicacionRepository(context)
    }


    var latitud by remember { mutableStateOf<Double?>(null) }
    var longitud by remember { mutableStateOf<Double?>(null) }
    var ubicacionCargando by remember { mutableStateOf(false) }
    var errorUbicacion by remember { mutableStateOf<String?>(null) }

    var descripcion by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf<Categoria?>(null) }
    var menuExpandido by remember { mutableStateOf(false) }
    var fotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var uriCamara by rememberSaveable { mutableStateOf<Uri?>(null) }
    var errorFoto by remember { mutableStateOf<String?>(null) }

    val solicitudPermisosUbicacion =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permisos ->

            val concedido =
                permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (concedido) {
                scope.launch {
                    ubicacionCargando = true
                    errorUbicacion = null

                    try {
                        val ubicacion = ubicacionRepository.obtenerUbicacion()

                        if (ubicacion != null) {
                            latitud = ubicacion.latitude
                            longitud = ubicacion.longitude
                        } else {
                            errorUbicacion =
                                "No fue posible obtener la ubicación. Verifica el GPS."
                        }
                    } catch (e: Exception) {
                        errorUbicacion = "Error al obtener la ubicación."
                    } finally {
                        ubicacionCargando = false
                    }
                }
            } else {
                errorUbicacion = "Debes conceder permiso de ubicación para continuar."
            }
        }

    val selectorImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            fotoUri = uri
            errorFoto = null
        }
    }

    val camara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { tomada ->
        if (tomada) {
            fotoUri = uriCamara
            errorFoto = null
        }
    }

    fun abrirCamara() {
        val uri = crearUriFoto(context)
        uriCamara = uri
        camara.launch(uri)
    }

    val permisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            abrirCamara()
        } else {
            errorFoto = "Debes permitir el uso de la cámara para tomar la foto."
        }
    }

    val imagenPrevia by produceState<android.graphics.Bitmap?>(
        initialValue = null,
        key1 = fotoUri
    ) {
        value = fotoUri?.let { uri ->
            withContext(Dispatchers.IO) { leerImagen(context, uri) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Nuevo reporte")

        ExposedDropdownMenuBox(
            expanded = menuExpandido,
            onExpandedChange = { menuExpandido = !menuExpandido }
        ) {
            OutlinedTextField(
                value = categoriaSeleccionada?.nombre ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Categoría del daño") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = menuExpandido
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = menuExpandido,
                onDismissRequest = { menuExpandido = false }
            ) {
                categorias.forEach { categoria ->
                    DropdownMenuItem(
                        text = { Text(categoria.nombre) },
                        onClick = {
                            categoriaSeleccionada = categoria
                            menuExpandido = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = descripcion,
            onValueChange = { if (it.length <= 500) descripcion = it },
            label = { Text("Describe el daño") },
            placeholder = {
                Text("Explica dónde está y qué problema presenta...")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 6
        )

        Text("${descripcion.length}/500 caracteres")

        Text("Ubicación del reporte")

        Button(
            onClick = {
                solicitudPermisosUbicacion.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            enabled = !ubicacionCargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (ubicacionCargando) {
                    "Obteniendo ubicación..."
                } else {
                    "Obtener mi ubicación"
                }
            )
        }

        val latitudActual = latitud
        val longitudActual = longitud
        if (latitudActual != null && longitudActual != null) {
            Text("Ubicación: ${formatearCoordenada(latitudActual)}, ${formatearCoordenada(longitudActual)}")
            MapaUbicacion(latitudActual, longitudActual)
        }

        if (errorUbicacion != null) {
            Text(errorUbicacion!!)
        }

        Text("Fotografía del daño")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val permitido = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (permitido) abrirCamara() else permisoCamara.launch(Manifest.permission.CAMERA)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (fotoUri == null) "Tomar foto" else "Tomar otra")
            }
            Button(
                onClick = {
                    selectorImagen.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Galería")
            }
        }

        if (imagenPrevia != null) {
            Image(
                bitmap = imagenPrevia!!.asImageBitmap(),
                contentDescription = "Fotografía seleccionada del daño",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Fit
            )
            Text("Fotografía seleccionada correctamente.")
        }

        if (errorFoto != null) {
            Text(errorFoto!!)
        }

        if (errorMessage != null) {
            Text(errorMessage)
        }


        Button(
            onClick = {
                categoriaSeleccionada?.let { categoria ->
                    fotoUri?.let { foto ->
                        val lat = latitud
                        val lon = longitud

                        if (lat != null && lon != null) {
                            onSubmit(
                                categoria.id,
                                descripcion.trim(),
                                foto,
                                lat,
                                lon
                            )
                        }
                    }
                }
            },
            enabled = !isLoading &&
                    categoriaSeleccionada != null &&
                    fotoUri != null &&
                    latitud != null &&
                    longitud != null &&
                    descripcion.trim().length >= 10 &&
                    descripcion.length <= 500,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "Enviando..." else "Continuar")
        }

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver a mis reportes")
        }
    }
}
