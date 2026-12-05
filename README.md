# Reporte de Daños Urbanos

Sistema multiplataforma para que los ciudadanos reporten daños en la ciudad (huecos, alumbrado, basuras, etc.)
con foto y ubicación, y para que un administrador los gestione.

Proyecto de la materia **Calidad de Software**.

| Componente | Tecnología | Usuario | Carpeta |
|---|---|---|---|
| API | Python, Django REST Framework, JWT | Todas las apps | `backend/` |
| Web | React, TypeScript, Leaflet | Público (mapa de reportes) | `web/` |
| Escritorio | Java, JavaFX | Administrador | `escritorio/` |
| Móvil | Kotlin, Jetpack Compose, Retrofit | Ciudadano | `movil/` |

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
└── entregables/    Ejecutables finales (.apk y .jar)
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

Los instaladores finales están en `entregables/`:

- `reporte-danos-urbanos.apk`: app móvil
- `panel-administracion.jar`: app de escritorio (requiere Java 21)

## Equipo

| Integrante | Componente |
|---|---|
| Mateo Osorio Montes | API, app móvil e infraestructura |
| Vanesa | Web |
| Alex | Escritorio |
| _Por definir_ | Pruebas y app móvil |

## Cómo contribuir

Ver [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md).
