# Contrato de la API (borrador)

Este contrato permite que la web, el escritorio y el móvil avancen con datos de prueba mientras se construye la API.
Si algo cambia, se actualiza aquí primero.

- **URL base:** `http://localhost:8000/api/` (local) / por definir (producción)
- **Autenticación:** JWT. Enviar el header `Authorization: Bearer <access>`.

## Autenticación

| Método | Ruta | Quién | Descripción |
|---|---|---|---|
| POST | `/auth/login/` | Todos | Devuelve `access` y `refresh` |
| POST | `/auth/refresh/` | Todos | Renueva el `access` |
| POST | `/auth/registro/` | Todos | Crea un ciudadano |
| GET | `/auth/perfil/` | Autenticado | Datos del usuario actual |
| POST | `/auth/cambiar-password/` | Autenticado | Cambia la contraseña |

```json
// POST /auth/login/  (en "username" va el usuario o el correo)
{ "username": "ciudadano", "password": "********" }
{ "username": "ciudadano@correo.com", "password": "********" }

// Respuesta 200
{
  "access": "eyJ...",
  "refresh": "eyJ...",
  "usuario": { "id": 1, "username": "ciudadano", "email": "...", "rol": "CIUDADANO" }
}

// Respuesta 401 si el usuario o la contraseña no coinciden
{ "detail": "Usuario, correo o contraseña incorrectos." }
```

```json
// POST /auth/cambiar-password/
{ "password_actual": "********", "password_nueva": "********" }

// Respuesta 200
{ "detail": "Contraseña actualizada correctamente." }
```

## Categorías

| Método | Ruta | Quién | Descripción |
|---|---|---|---|
| GET | `/categorias/` | Autenticado | Lista de categorías |

```json
[
  { "id": 1, "nombre": "Hueco en la vía" },
  { "id": 2, "nombre": "Alumbrado público" }
]
```

## Reportes

| Método | Ruta | Quién | Descripción |
|---|---|---|---|
| GET | `/reportes/` | Autenticado | Lista (filtros: `?estado=`, `?categoria=`). El administrador ve todos; el ciudadano solo los suyos |
| GET | `/reportes/{id}/` | Autenticado | Detalle con historial. Un ciudadano que pide un reporte ajeno recibe 404 |
| POST | `/reportes/` | Ciudadano | Crear (multipart, con foto) |
| GET | `/reportes/mis-reportes/` | Ciudadano | Reportes del usuario actual |
| PATCH | `/reportes/{id}/estado/` | Administrador | Cambiar estado |
| PATCH | `/reportes/{id}/prioridad/` | Administrador | Cambiar prioridad |
| GET | `/reportes/estadisticas/` | Administrador | Totales para el panel |

### Estados

`PENDIENTE → EN_REVISION → EN_PROCESO → RESUELTO`. Desde `PENDIENTE` o `EN_REVISION` también se puede pasar a `RECHAZADO`.

### Reporte (respuesta)

```json
{
  "id": 1,
  "ciudadano": "ciudadano",
  "categoria": 1,
  "categoria_nombre": "Hueco en la vía",
  "descripcion": "Hueco grande en el carril derecho",
  "foto": "http://localhost:8000/media/reportes/2026/12/foto.jpg",
  "latitud": "6.244203",
  "longitud": "-75.581212",
  "direccion": "Carrera 70, Medellín, Antioquia",
  "estado": "PENDIENTE",
  "prioridad": "MEDIA",
  "fecha_creacion": "2026-12-05T14:30:00-05:00"
}
```

El listado (y `mis-reportes`) viene paginado de a 10. Se pide otra página con `?page=2`:

```json
{ "count": 25, "total_paginas": 3, "pagina": 1, "results": [ /* reportes */ ] }
```

### Crear reporte (multipart/form-data)

| Campo | Tipo | Obligatorio |
|---|---|---|
| `categoria` | número | Sí |
| `descripcion` | texto (10 a 500 caracteres) | Sí |
| `foto` | imagen JPG o PNG, máximo 5 MB | Sí |
| `latitud` | decimal (-90 a 90) | Sí |
| `longitud` | decimal (-180 a 180) | Sí |

### Detalle (incluye historial)

```json
{
  "id": 1,
  "estado": "EN_REVISION",
  "seguimientos": [
    {
      "estado_anterior": "PENDIENTE",
      "estado_nuevo": "EN_REVISION",
      "comentario": "Se envía cuadrilla",
      "usuario": "admin",
      "fecha": "2026-12-06T09:00:00-05:00"
    }
  ]
}
```

### Cambiar estado

```json
// PATCH /reportes/1/estado/
{ "estado": "EN_REVISION", "comentario": "Se envía cuadrilla" }
```

### Estadísticas

```json
{
  "total": 25,
  "por_estado": { "PENDIENTE": 10, "RESUELTO": 8 },
  "por_categoria": { "Hueco en la vía": 12 },
  "horas_promedio_resolucion": 36.5
}
```
