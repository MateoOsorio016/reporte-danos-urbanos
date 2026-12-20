package co.edu.reportes.movil.ui.theme

import androidx.compose.ui.graphics.Color

val Asfalto = Color(0xFF2A2E33)
val AsfaltoClaro = Color(0xFF454B52)
val TextoSobreAsfalto = Color(0xFFB8BEC5)
val Concreto = Color(0xFFE6E8E6)
val Superficie = Color(0xFFFFFFFF)
val Senal = Color(0xFFF2B705)
val Tinta = Color(0xFF1E2226)
val TextoSecundario = Color(0xFF5F666E)
val Linea = Color(0xFFD2D5D3)
val ColorError = Color(0xFFB3261E)

fun colorEstado(estado: String): Color = when (estado) {
    "EN_REVISION" -> Color(0xFF2F6DAE)
    "EN_PROCESO" -> Color(0xFFC9711A)
    "RESUELTO" -> Color(0xFF2E8551)
    "RECHAZADO" -> Color(0xFFB3261E)
    else -> Color(0xFF7A828B)
}
