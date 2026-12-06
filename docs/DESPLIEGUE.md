# Despliegue de la API en PythonAnywhere

Guía para publicar el backend en el plan gratuito de PythonAnywhere. En todos los comandos,
reemplaza `USUARIO` por tu nombre de usuario de PythonAnywhere.

La API queda en: `https://USUARIO.pythonanywhere.com/api/`

## 1. Crear la cuenta

1. Entrar a https://www.pythonanywhere.com y crear una cuenta **Beginner** (gratis).
2. El nombre de usuario define la URL, así que conviene uno corto y claro.

## 2. Clonar el repositorio

En la pestaña **Consoles**, abrir una consola **Bash**:

```bash
git clone https://github.com/MateoOsorio016/reporte-danos-urbanos.git
```

Si el repositorio es privado, GitHub pide usuario y contraseña. En la contraseña va un
**token personal** (GitHub → Settings → Developer settings → Personal access tokens →
Fine-grained, con permiso de solo lectura sobre este repositorio), no la contraseña de la cuenta.

## 3. Crear el entorno virtual e instalar dependencias

```bash
mkvirtualenv --python=/usr/bin/python3.12 reportes-venv
cd ~/reporte-danos-urbanos/backend
pip install -r requirements.txt
```

## 4. Crear el archivo `.env` de producción

Generar una clave secreta:

```bash
python -c "from django.core.management.utils import get_random_secret_key; print(get_random_secret_key())"
```

Crear el archivo:

```bash
nano ~/reporte-danos-urbanos/backend/.env
```

Contenido (sin variables de base de datos: en producción se usa SQLite):

```
DJANGO_SECRET_KEY=la-clave-generada
DJANGO_DEBUG=False
DJANGO_ALLOWED_HOSTS=USUARIO.pythonanywhere.com
CORS_ALLOWED_ORIGINS=http://localhost:5173
CSRF_TRUSTED_ORIGINS=https://USUARIO.pythonanywhere.com
GEOCODIFICACION_ACTIVA=False
```

Guardar con `Ctrl+O`, `Enter`, y salir con `Ctrl+X`.

Cuando la web esté publicada (por ejemplo en Vercel), se agrega su dominio a `CORS_ALLOWED_ORIGINS`
separado por comas.

## 5. Preparar la base de datos y los archivos estáticos

```bash
python manage.py migrate
python manage.py collectstatic --noinput
python manage.py createsuperuser
```

## 6. Crear la aplicación web

En la pestaña **Web**:

1. **Add a new web app** → **Manual configuration** (no elegir la opción "Django") → **Python 3.12**.
2. En **Code**:
   - Source code: `/home/USUARIO/reporte-danos-urbanos/backend`
   - Working directory: `/home/USUARIO/reporte-danos-urbanos/backend`
3. En **Virtualenv**: `/home/USUARIO/.virtualenvs/reportes-venv`
4. Abrir el **WSGI configuration file**, borrar todo su contenido y dejar:

```python
import os
import sys

ruta = "/home/USUARIO/reporte-danos-urbanos/backend"
if ruta not in sys.path:
    sys.path.insert(0, ruta)

os.environ["DJANGO_SETTINGS_MODULE"] = "config.settings"

from django.core.wsgi import get_wsgi_application

application = get_wsgi_application()
```

5. En **Static files** agregar dos rutas:

| URL | Directory |
|---|---|
| `/static/` | `/home/USUARIO/reporte-danos-urbanos/backend/staticfiles` |
| `/media/` | `/home/USUARIO/reporte-danos-urbanos/backend/media` |

6. En **Security**, activar **Force HTTPS**.
7. Presionar **Reload**.

## 7. Verificar

- `https://USUARIO.pythonanywhere.com/api/categorias/` debe responder `[]`.
- `https://USUARIO.pythonanywhere.com/admin/` debe mostrar el panel con estilos.

Si algo falla, revisar el **Error log** en la pestaña Web.

## 8. Cargar los datos iniciales

Desde `/admin/`:

1. **Categorías**: Hueco en la vía, Alumbrado público, Basuras, Señalización, Alcantarillado, Otro.
2. **Usuarios**: uno por integrante con rol **Administrador**, y un usuario adicional con rol
   **Ciudadano** para las pruebas de permisos.

Cada integrante cambia su contraseña con `POST /api/auth/cambiar-password/`.

## 9. Actualizar después de cambios

Cada vez que se integren cambios en `main`:

```bash
workon reportes-venv
cd ~/reporte-danos-urbanos
git pull
cd backend
pip install -r requirements.txt
python manage.py migrate
python manage.py collectstatic --noinput
```

Luego presionar **Reload** en la pestaña Web.

## 10. Mantenimiento

- La aplicación gratuita debe renovarse periódicamente con el botón **Run until...** de la pestaña Web.
  PythonAnywhere envía un correo antes de que venza.
- El plan gratuito tiene 512 MB de disco: usar fotos livianas en las pruebas.
