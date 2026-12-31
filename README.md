# Reporte de Daños Urbanos

Sistema multiplataforma para que los ciudadanos reporten daños en la ciudad (huecos, alumbrado, basuras, etc.)
con foto y ubicación, y para que un administrador los gestione.

Proyecto de la materia **Calidad de Software**.

| Componente | Tecnología | Usuario | Carpeta |
|---|---|---|---|
| API | Python, Django REST Framework, JWT | Todas las apps | `backend/` |
| Web | React, TypeScript, Leaflet | Administrador | `web/` |
| Escritorio | Java, JavaFX | Administrador | `escritorio/` |
| Móvil | Kotlin, Jetpack Compose, Retrofit | Ciudadano y administrador | `movil/` |

La API está publicada en `https://mateosorio016.pythonanywhere.com/api/`. La web, el escritorio y la app móvil se conectan a esa dirección, así que no hace falta levantar el backend en el computador para usarlas.

## Estructura del repositorio

```
├── backend/        API en Django REST Framework
├── web/            Sitio web en React + TypeScript
├── escritorio/     App de escritorio en JavaFX (Maven)
├── movil/          App Android en Kotlin
├── docs/
│   ├── API.md          Contrato de la API
│   ├── CONTRIBUTING.md Ramas, commits y pull requests
│   ├── uml/            Diagramas UML
│   ├── pruebas/        Evidencias de pruebas
│   └── metricas/       Reportes métricos y de SonarQube
```

## Requisitos

- Python 3.12 o superior
- Node.js 20 o superior
- JDK 21 y Maven 3.9
- Android Studio (para la app móvil)

## Instalación y ejecución

### API (backend)

```bash
cd backend
python -m venv .venv
# Windows: .venv\Scripts\activate   |   Linux/Mac: source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env
python manage.py migrate
python manage.py createsuperuser
python manage.py runserver
```

API disponible en `http://localhost:8000/api/` y panel de Django en `http://localhost:8000/admin/`.

Pruebas:

```bash
pytest --cov=.
```

### Web

```bash
cd web
npm install
cp .env.example .env
npm run dev
```

Disponible en `http://localhost:5173`.

### Escritorio

```bash
cd escritorio
mvn javafx:run      # ejecutar en desarrollo
mvn package         # genera target/panel-administracion.jar
java -jar target/panel-administracion.jar
```

### Móvil

Ver [movil/README.md](movil/README.md).

## Ejecutables

Los ejecutables están publicados en [Releases](https://github.com/MateoOsorio016/reporte-danos-urbanos/releases):

- `app-debug.apk` (release `movil-v0.2.0`): app móvil, Android 8.0 o superior.
- `panel-administracion.jar` (release `escritorio-v1.0.0`): app de escritorio, requiere Java 21 o superior. Se abre con `java -jar panel-administracion.jar`.

## Equipo

| Integrante | Componente |
|---|---|
| Mateo Osorio Montes | API, infraestructura e integración continua |
| Kely Vanesa Serna Herrera | Web |
| Álvaro Alexander Meza Gamboa | Escritorio |
| Diego Andrés Noriega Gómez | App móvil y pruebas |

## Cómo contribuir

Ver [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md).
