# App móvil: Reporte de daños urbanos

Aplicación Android desarrollada con Kotlin, Jetpack Compose y Retrofit para que los ciudadanos puedan iniciar sesión, consultar sus reportes y registrar nuevos daños urbanos con fotografía y ubicación GPS.

## Cómo crear el proyecto (solo una persona, una vez)

1. Android Studio → **New Project** → **Empty Activity** (Jetpack Compose).
2. Configuración:
   - **Name:** Reporte Danos Urbanos
   - **Package name:** `co.edu.reportes.movil`
   - **Save location:** esta carpeta `movil/` del repositorio
   - **Language:** Kotlin
   - **Minimum SDK:** API 26 (Android 8.0)
   - **Build configuration language:** Kotlin DSL
3. Agregar en `app/build.gradle.kts` las dependencias de Retrofit:
   ```kotlin
   implementation("com.squareup.retrofit2:retrofit:2.11.0")
   implementation("com.squareup.retrofit2:converter-gson:2.11.0")
   ```
4. Agregar los permisos necesarios en `AndroidManifest.xml`:
   ```xml
   <uses-permission android:name="android.permission.INTERNET" />
   <uses-permission android:name="android.permission.CAMERA" />
   <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
   ```
5. Hacer commit y push del proyecto generado.

## Estructura de paquetes

```text
co.edu.reportes.movil
├── data/        # Retrofit, modelos y repositorios
├── ui/          # Pantallas (Compose)
│   ├── login/
│   ├── reportes/
│   └── nuevo/
└── MainActivity.kt
```

## Configuración de la URL de la API

La app usa la API publicada en PythonAnywhere, así que funciona en cualquier emulador o celular con internet, sin levantar el backend en el computador.

**Archivo:** `app/src/main/java/co/edu/reportes/movil/data/remote/RetrofitClient.kt`

```kotlin
const val SERVER_BASE_URL = "https://mateosorio016.pythonanywhere.com/"
```

### Probar contra el backend local (opcional)

Solo si se necesita probar cambios del backend antes de desplegarlos:

1. Cambiar `SERVER_BASE_URL` por `http://10.0.2.2:8000/` (emulador) o por la IP del computador en la red Wi-Fi (celular físico; se consulta con `ipconfig`).
2. Iniciar Django escuchando conexiones externas, con esa IP en `DJANGO_ALLOWED_HOSTS`:
   ```bash
   python manage.py runserver 0.0.0.0:8000
   ```
3. Como la app no permite tráfico sin cifrar (`http`), agregar temporalmente `android:usesCleartextTraffic="true"` en el `AndroidManifest.xml`.

Antes de subir cambios, dejar otra vez la URL de PythonAnywhere y quitar `usesCleartextTraffic`.

## Qué hace la app

- Inicia sesión con usuario o correo. La sesión queda guardada en el celular y el token se renueva solo cuando vence.
- Muestra "Mis reportes" de a 10 por página, con botones para pasar de página.
- Crea reportes con categoría, descripción, ubicación GPS y una foto tomada con la cámara o elegida de la galería. La foto se reduce a 1600 px y se envía en JPG para no pasar el límite de 5 MB.

## Pruebas

Las pruebas unitarias están en `app/src/test`. Para correrlas:

```bash
./gradlew testDebugUnitTest
```

En Windows: `gradlew.bat testDebugUnitTest`.

## Generar el APK

Desde Android Studio:

**Build → Build APK(s)**

También se puede generar desde la terminal, ubicándose en la carpeta `movil/`:

```bash
./gradlew assembleDebug
```

El APK de depuración se encuentra en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Copiar el archivo generado a `entregables/` cuando corresponda.
