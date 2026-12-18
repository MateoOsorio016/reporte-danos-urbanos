package co.edu.reportes.movil.data.repository

import co.edu.reportes.movil.data.model.CrearReporteRequest
import co.edu.reportes.movil.data.model.Reporte
import co.edu.reportes.movil.data.remote.RetrofitClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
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
            categoria = request.categoria.toString()
                .toRequestBody(tipoTexto),
            descripcion = request.descripcion
                .toRequestBody(tipoTexto),
            latitud = String.format(
                java.util.Locale.US,
                "%.6f",
                request.latitud
            ).toRequestBody(tipoTexto),

            longitud = String.format(
                java.util.Locale.US,
                "%.6f",
                request.longitud
            ).toRequestBody(tipoTexto),
            foto = foto
        )
    }
}