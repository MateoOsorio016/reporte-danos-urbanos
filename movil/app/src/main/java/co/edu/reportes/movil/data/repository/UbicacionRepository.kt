package co.edu.reportes.movil.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private const val VIGENCIA_RECIENTE_MS = 2 * 60 * 1000L
private const val VIGENCIA_RESPALDO_MS = 30 * 60 * 1000L
private const val TIEMPO_MAXIMO_MS = 15_000L

class UbicacionRepository(private val context: Context) {

    private fun tienePermiso(permiso: String): Boolean =
        ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun obtenerUbicacion(): Location? = suspendCancellableCoroutine { continuation ->

        val permisoPreciso = tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION)
        val permisoAproximado = tienePermiso(Manifest.permission.ACCESS_COARSE_LOCATION)

        if (!permisoPreciso && !permisoAproximado) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }

        val gestor = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

        val candidatos = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            if (permisoPreciso) add(LocationManager.GPS_PROVIDER)
        }
        val proveedores = candidatos.filter {
            runCatching { gestor.isProviderEnabled(it) }.getOrDefault(false)
        }

        if (proveedores.isEmpty()) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }

        val conocidas = proveedores.mapNotNull {
            runCatching { gestor.getLastKnownLocation(it) }.getOrNull()
        }
        val ahora = System.currentTimeMillis()
        val reciente = conocidas
            .filter { ahora - it.time < VIGENCIA_RECIENTE_MS }
            .minByOrNull { it.accuracy }

        if (reciente != null) {
            continuation.resume(reciente)
            return@suspendCancellableCoroutine
        }

        val respaldo = conocidas
            .filter { ahora - it.time < VIGENCIA_RESPALDO_MS }
            .maxByOrNull { it.time }

        val manejador = Handler(Looper.getMainLooper())
        val oyentes = mutableListOf<LocationListener>()

        fun terminar(resultado: Location?) {
            manejador.removeCallbacksAndMessages(null)
            oyentes.forEach { gestor.removeUpdates(it) }
            oyentes.clear()
            if (continuation.isActive) continuation.resume(resultado)
        }

        proveedores.forEach { proveedor ->
            val oyente = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    terminar(location)
                }

                override fun onProviderEnabled(provider: String) {}

                override fun onProviderDisabled(provider: String) {}

                @Deprecated("Requerido en versiones antiguas de Android")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            }
            try {
                gestor.requestLocationUpdates(proveedor, 0L, 0f, oyente, Looper.getMainLooper())
                oyentes.add(oyente)
            } catch (e: Exception) {
                gestor.removeUpdates(oyente)
            }
        }

        if (oyentes.isEmpty()) {
            continuation.resume(respaldo)
            return@suspendCancellableCoroutine
        }

        manejador.postDelayed({ terminar(respaldo) }, TIEMPO_MAXIMO_MS)

        continuation.invokeOnCancellation {
            manejador.post { terminar(null) }
        }
    }
}
