package co.edu.reportes.movil.data.repository

import co.edu.reportes.movil.data.model.Categoria
import co.edu.reportes.movil.data.remote.RetrofitClient

class CategoriaRepository {

    suspend fun obtenerCategorias(token: String): List<Categoria> {
        return RetrofitClient.apiService.obtenerCategorias(
            token = "Bearer $token"
        )
    }
}
