# App móvil (Kotlin)

Este proyecto se crea con el asistente de Android Studio, porque así queda con
las versiones de Gradle y del SDK correctas para el computador de cada uno.

## Cómo crearlo (solo una persona, una vez)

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
4. Agregar los permisos en `AndroidManifest.xml`:
   ```xml
   <uses-permission android:name="android.permission.INTERNET" />
   <uses-permission android:name="android.permission.CAMERA" />
   <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
   ```
5. Hacer commit y push del proyecto generado.

## Estructura sugerida de paquetes

```
co.edu.reportes.movil
├── data/        # Retrofit, modelos y repositorios
├── ui/          # Pantallas (Compose)
│   ├── login/
│   ├── reportes/
│   └── nuevo/
└── MainActivity.kt
```

## URL de la API

- Emulador: `http://10.0.2.2:8000/api/` (equivale al localhost del computador)
- Producción: la URL donde se despliegue la API

## Generar el .apk

Android Studio → **Build** → **Build APK(s)**. Copiar el archivo a `entregables/`.
