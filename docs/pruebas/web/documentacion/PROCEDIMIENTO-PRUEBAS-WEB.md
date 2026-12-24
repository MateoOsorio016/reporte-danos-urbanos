# Procedimiento de pruebas web

## 1. Objetivo

Establecer los pasos para ejecutar las pruebas automatizadas de la aplicación web del proyecto Reporte de Daños Urbanos, utilizando Selenium y pytest.

## 2. Herramientas

- Python y pip.
- Node.js y npm.
- Google Chrome.
- Selenium 4.55.0.
- pytest 9.2.0.
- Vite Preview para servir la aplicación compilada.

## 3. Preparación del entorno

Desde la raíz del repositorio, activar el entorno virtual:

    source .venv-selenium/Scripts/activate

Instalar las dependencias de pruebas:

    python -m pip install -r web/e2e/requirements.txt

## 4. Construcción de la aplicación

Ingresar a la carpeta web:

    cd web

Instalar las dependencias del proyecto:

    npm ci --ignore-scripts

Construir la aplicación:

    npm run build

## 5. Inicio del servidor de pruebas

Iniciar el servidor de vista previa:

    npm run preview -- --host 127.0.0.1

Mantener esta terminal abierta. Por defecto, la aplicación estará disponible en:

    http://localhost:4173

## 6. Ejecución de las pruebas

Abrir una segunda terminal Git Bash y ubicarse en la raíz del repositorio.

Activar el entorno virtual:

    source .venv-selenium/Scripts/activate

Ejecutar la suite automatizada:

    python -m pytest web/e2e/test_map.py -v

La ejecución utiliza Google Chrome en modo headless.

Si se requiere utilizar otra dirección para la aplicación, se puede definir la variable WEB_URL antes de ejecutar pytest. Por defecto, se utiliza http://localhost:4173.

## 7. Alcance y limitaciones

Las pruebas simulan las respuestas de la API mediante interceptación de solicitudes fetch en el navegador. Por tanto, verifican el comportamiento de la interfaz web ante los datos simulados.

Estas pruebas no constituyen una validación de integración con el backend real, autenticación contra el servidor publicado ni persistencia de datos.

## 8. Versiones del entorno de referencia

Entorno local utilizado para la ejecución del 24 de diciembre de 2026:

- Python 3.14.7.
- Node.js 24.20.0.
- npm 11.19.0.
- Selenium 4.55.0.
- pytest 9.2.0.
- Google Chrome 159.0.8154.112.

Las versiones de Python y Node.js configuradas en GitHub Actions son diferentes: Python 3.12 y Node.js 22.
