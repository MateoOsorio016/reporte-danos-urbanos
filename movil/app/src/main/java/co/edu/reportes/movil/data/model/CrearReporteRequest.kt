package co.edu.reportes.movil.data.model

data class CrearReporteRequest(
    val categoria: Int,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double
)