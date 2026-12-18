package co.edu.reportes.movil.data.repository

import co.edu.reportes.movil.data.model.ReporteResponse
import co.edu.reportes.movil.data.remote.RetrofitClient

class ReporteRepository {

    suspend fun obtenerMisReportes(token: String): ReporteResponse {
        return RetrofitClient.apiService.obtenerMisReportes(
            token = "Bearer $token"
        )
    }
}