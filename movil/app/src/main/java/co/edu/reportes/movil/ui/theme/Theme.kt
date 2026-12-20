package co.edu.reportes.movil.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val Colores = lightColorScheme(
    primary = Asfalto,
    onPrimary = Superficie,
    primaryContainer = Concreto,
    onPrimaryContainer = Tinta,
    secondary = Senal,
    onSecondary = Tinta,
    background = Concreto,
    onBackground = Tinta,
    surface = Superficie,
    onSurface = Tinta,
    surfaceVariant = Concreto,
    onSurfaceVariant = TextoSecundario,
    surfaceContainer = Superficie,
    surfaceContainerLow = Superficie,
    surfaceContainerHigh = Superficie,
    surfaceContainerHighest = Superficie,
    outline = Linea,
    outlineVariant = Linea,
    error = ColorError
)

private val Formas = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun ReporteDanosUrbanosTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = Colores,
        typography = Typography,
        shapes = Formas,
        content = content
    )
}
