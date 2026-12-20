package co.edu.reportes.movil.data.remote

import co.edu.reportes.movil.data.model.Categoria
import co.edu.reportes.movil.data.model.LoginRequest
import co.edu.reportes.movil.data.model.LoginResponse
import co.edu.reportes.movil.data.model.RefreshRequest
import co.edu.reportes.movil.data.model.RefreshResponse
import co.edu.reportes.movil.data.model.Reporte
import co.edu.reportes.movil.data.model.ReporteResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ApiService {

    @POST("auth/login/")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @POST("auth/refresh/")
    suspend fun refresh(
        @Body request: RefreshRequest
    ): RefreshResponse

    @GET("reportes/mis-reportes/")
    suspend fun obtenerMisReportes(
        @Header("Authorization") token: String,
        @Query("page") pagina: Int
    ): ReporteResponse

    @GET("reportes/")
    suspend fun obtenerTodosLosReportes(
        @Header("Authorization") token: String,
        @Query("page") pagina: Int
    ): ReporteResponse

    @GET("categorias/")
    suspend fun obtenerCategorias(
        @Header("Authorization") token: String
    ): List<Categoria>

    @Multipart
    @POST("reportes/")
    suspend fun crearReporte(
        @Header("Authorization") token: String,
        @Part("categoria") categoria: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("latitud") latitud: RequestBody,
        @Part("longitud") longitud: RequestBody,
        @Part foto: MultipartBody.Part
    ): Reporte
}
