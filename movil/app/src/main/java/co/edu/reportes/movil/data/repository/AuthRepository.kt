package co.edu.reportes.movil.data.repository

import co.edu.reportes.movil.data.model.LoginRequest
import co.edu.reportes.movil.data.model.LoginResponse
import co.edu.reportes.movil.data.remote.RetrofitClient

class AuthRepository {

    suspend fun login(
        username: String,
        password: String
    ): LoginResponse {
        val request = LoginRequest(
            username = username,
            password = password
        )

        return RetrofitClient.apiService.login(request)
    }
}