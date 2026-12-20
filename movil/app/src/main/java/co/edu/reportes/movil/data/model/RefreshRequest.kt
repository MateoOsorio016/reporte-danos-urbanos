package co.edu.reportes.movil.data.model

data class RefreshRequest(
    val refresh: String
)

data class RefreshResponse(
    val access: String,
    val refresh: String?
)
