package co.edu.reportes.movil.data.model

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    val access: String,
    val refresh: String,
    val usuario: Usuario
)

data class Usuario(
    val id: Int,
    val username: String,
    val email: String,
    @SerializedName("first_name")
    val firstName: String,
    @SerializedName("last_name")
    val lastName: String,
    val telefono: String?,
    val rol: String
)