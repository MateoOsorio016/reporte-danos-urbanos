package co.edu.reportes.movil.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    const val SERVER_BASE_URL = "https://mateosorio016.pythonanywhere.com/"
    private const val BASE_URL = "${SERVER_BASE_URL}api/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
