package co.edu.reportes.movil.data.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File

fun crearUriFoto(context: Context): Uri {
    val carpeta = File(context.cacheDir, "fotos").apply { mkdirs() }
    val archivo = File(carpeta, "reporte_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.archivos", archivo)
}

fun leerImagen(context: Context, uri: Uri): Bitmap? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val fuente = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(fuente) { decodificador, informacion, _ ->
            decodificador.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val escala = escalaParaLadoMaximo(informacion.size.width, informacion.size.height)
            if (escala < 1f) {
                decodificador.setTargetSize(
                    (informacion.size.width * escala).toInt(),
                    (informacion.size.height * escala).toInt()
                )
            }
        }
    } else {
        leerImagenAntigua(context, uri)
    }
} catch (e: Exception) {
    null
}

private fun leerImagenAntigua(context: Context, uri: Uri): Bitmap? {
    val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
    val opciones = BitmapFactory.Options().apply {
        inSampleSize = muestreoParaLadoMaximo(limites.outWidth, limites.outHeight)
    }
    val imagen = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opciones)
    } ?: return null
    val escala = escalaParaLadoMaximo(imagen.width, imagen.height)
    if (escala >= 1f) return imagen
    return Bitmap.createScaledBitmap(
        imagen,
        (imagen.width * escala).toInt(),
        (imagen.height * escala).toInt(),
        true
    )
}

fun comprimirImagen(context: Context, uri: Uri): ByteArray? {
    val imagen = leerImagen(context, uri) ?: return null
    return ByteArrayOutputStream().use { salida ->
        imagen.compress(Bitmap.CompressFormat.JPEG, 80, salida)
        salida.toByteArray()
    }
}
