package co.edu.reportes.movil.data.repository

import co.edu.reportes.movil.data.model.CrearReporteRequest
import co.edu.reportes.movil.data.model.Reporte
import co.edu.reportes.movil.data.remote.RetrofitClient
import co.edu.reportes.movil.data.util.formatearCoordenada
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class CrearReporteRepository {

    suspend fun crearReporte(
        token: String,
        request: CrearReporteRequest,
        foto: MultipartBody.Part
    ): Reporte {

        val tipoTexto = "text/plain".toMediaType()

        return RetrofitClient.apiService.crearReporte(
            token = "Bearer $token",
            categoria = request.categoria.toString().toRequestBody(tipoTexto),
            descripcion = request.descripcion.toRequestBody(tipoTexto),
            latitud = formatearCoordenada(request.latitud).toRequestBody(tipoTexto),
            longitud = formatearCoordenada(request.longitud).toRequestBody(tipoTexto),
            foto = foto
        )
    }
}
