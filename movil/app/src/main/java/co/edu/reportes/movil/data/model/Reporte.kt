package co.edu.reportes.movil.data.model

data class Reporte(
    val id: Int,
    val ciudadano: String,
    val categoria: Int,
    val categoria_nombre: String,
    val estado: String,
    val estado_display: String?,
    val descripcion: String,
    val prioridad: String,
    val foto: String?,
    val latitud: String?,
    val longitud: String?,
    val direccion: String?,
    val fecha_creacion: String,
    val fecha_actualizacion: String?
)