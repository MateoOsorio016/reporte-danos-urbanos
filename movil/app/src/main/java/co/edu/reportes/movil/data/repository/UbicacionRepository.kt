package co.edu.reportes.movil.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class UbicacionRepository(private val context: Context) {

    @Suppress("DEPRECATION")
    suspend fun obtenerUbicacion(): Location? =
        suspendCancellableCoroutine { continuation ->

            val permisoPreciso = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            val permisoAproximado = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!permisoPreciso && !permisoAproximado) {
                continuation.resume(null)
                return@suspendCancellableCoroutine
            }

            val locationManager =
                context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

            val provider = when {
                permisoPreciso &&
                        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                    LocationManager.GPS_PROVIDER

                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                    LocationManager.NETWORK_PROVIDER

                else -> null
            }

            if (provider == null) {
                continuation.resume(null)
                return@suspendCancellableCoroutine
            }

            val handler = Handler(Looper.getMainLooper())

            val listener = object : LocationListener {

                override fun onLocationChanged(location: Location) {
                    if (continuation.isActive) {
                        continuation.resume(location)
                    }
                }

                override fun onProviderEnabled(provider: String) {}

                override fun onProviderDisabled(provider: String) {}

                @Deprecated("Deprecated by Android")
                override fun onStatusChanged(
                    provider: String?,
                    status: Int,
                    extras: Bundle?
                ) {}
            }

            val timeout = Runnable {
                if (continuation.isActive) {
                    continuation.resume(null)
                }
            }

            try {
                locationManager.requestSingleUpdate(
                    provider,
                    listener,
                    Looper.getMainLooper()
                )

                handler.postDelayed(timeout, 20_000)

                continuation.invokeOnCancellation {
                    handler.removeCallbacks(timeout)
                    locationManager.removeUpdates(listener)
                }

            } catch (e: SecurityException) {
                continuation.resume(null)
            }
        }
}