# App móvil (Kotlin)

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

La aplicación móvil necesita conectarse al servidor Django del proyecto. La dirección IP depende del entorno desde el que se ejecute.

**Archivo que se debe modificar:**

`app/src/main/java/co/edu/reportes/movil/data/remote/RetrofitClient.kt`

En ese archivo se encuentra la constante:

```kotlin
const val SERVER_BASE_URL = "http://192.168.1.11:8000/"
```

**IMPORTANTE:** `192.168.1.11` es la IP del computador utilizado durante el desarrollo. No es una dirección universal. Cada integrante debe verificar y configurar la IP de su propio equipo.

### 1. Si se utiliza el emulador de Android Studio

Configurar la dirección:

```kotlin
const val SERVER_BASE_URL = "http://10.0.2.2:8000/"
```

`10.0.2.2` permite que el emulador acceda al `localhost` del computador.

### 2. Si se utiliza un celular físico

Se deben cumplir estos pasos:

1. Conectar el celular y el computador a la misma red Wi-Fi.
2. En Windows, abrir CMD o PowerShell y ejecutar:
   ```powershell
   ipconfig
   ```
3. Buscar el adaptador Wi-Fi y localizar su dirección IPv4.
4. Copiar esa dirección en `SERVER_BASE_URL`.

Ejemplo:

```kotlin
const val SERVER_BASE_URL = "http://192.168.1.11:8000/"
```

Si la IP del computador es diferente, se debe reemplazar `192.168.1.11` por la dirección encontrada.

### 3. Iniciar el servidor Django

Desde Git Bash, abrir una terminal y ejecutar:

```bash
cd /c/Dev/reporte-danos-urbanos/backend
source .venv/Scripts/activate
```

Configurar los hosts permitidos, incluyendo la IP del computador:

```bash
export DJANGO_ALLOWED_HOSTS="localhost,127.0.0.1,10.0.2.2,192.168.1.11"
```

Si la IP del equipo es diferente, reemplazar `192.168.1.11` por la dirección correspondiente.

Iniciar Django escuchando conexiones externas:

```bash
python manage.py runserver 0.0.0.0:8000
```

**Importante:** mantener abierta esta terminal mientras se utiliza la aplicación. El servidor debe estar activo para que Android pueda consumir la API.

### 4. Después de cambiar la IP

Cuando se modifique `SERVER_BASE_URL`, se debe volver a compilar la aplicación e instalar la nueva versión en el dispositivo.

Desde la carpeta `movil/`:

```bash
./gradlew assembleDebug
```

### 5. Entorno de producción

Cuando la API esté desplegada en un servidor, se debe configurar su URL pública mediante HTTPS. No se debe utilizar una IP privada de desarrollo como `192.168.1.11`.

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