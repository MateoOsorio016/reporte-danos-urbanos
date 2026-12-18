package co.edu.reportes.movil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import co.edu.reportes.movil.ui.theme.ReporteDanosUrbanosTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            ReporteDanosUrbanosTheme {
                ReporteApp()
            }
        }
    }
}