package co.edu.reportes.movil.data.repository

import android.content.Context
import co.edu.reportes.movil.data.model.LoginResponse
import co.edu.reportes.movil.data.model.RefreshRequest
import co.edu.reportes.movil.data.remote.RetrofitClient
import retrofit2.HttpException

class SesionVencidaException : Exception("La sesión venció.")

class SesionRepository(context: Context) {

    private val preferencias = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    val access: String?
        get() = preferencias.getString("access", null)

    val nombre: String
        get() = preferencias.getString("nombre", null).orEmpty()

    val esAdministrador: Boolean
        get() = preferencias.getString("rol", null) == "ADMINISTRADOR"

    fun guardar(respuesta: LoginResponse) {
        val nombre = respuesta.usuario.firstName.ifBlank { respuesta.usuario.username }
        preferencias.edit()
            .putString("access", respuesta.access)
            .putString("refresh", respuesta.refresh)
            .putString("nombre", nombre)
            .putString("rol", respuesta.usuario.rol)
            .apply()
    }

    fun cerrar() {
        preferencias.edit().clear().apply()
    }

    suspend fun renovarToken(): String? {
        val refresh = preferencias.getString("refresh", null) ?: return null
        return try {
            val respuesta = RetrofitClient.apiService.refresh(RefreshRequest(refresh))
            val editor = preferencias.edit().putString("access", respuesta.access)
            if (respuesta.refresh != null) editor.putString("refresh", respuesta.refresh)
            editor.apply()
            respuesta.access
        } catch (e: HttpException) {
            null
        }
    }
}
