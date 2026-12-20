package co.edu.reportes.movil.data.repository

import co.edu.reportes.movil.data.model.ReporteResponse
import co.edu.reportes.movil.data.remote.RetrofitClient

class ReporteRepository {

    suspend fun obtenerReportes(token: String, pagina: Int, todos: Boolean): ReporteResponse {
        val autorizacion = "Bearer $token"
        return if (todos) {
            RetrofitClient.apiService.obtenerTodosLosReportes(autorizacion, pagina)
        } else {
            RetrofitClient.apiService.obtenerMisReportes(autorizacion, pagina)
        }
    }
}
