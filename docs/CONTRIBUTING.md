# Cómo trabajamos en el repositorio

Estas reglas sirven para la nota de trabajo colaborativo (40%) y como evidencia de ISO 9001.

## Ramas

- `main`: versión estable que se entrega. Nadie sube cambios directo aquí.
- `develop`: donde se integra el trabajo de todos.
- `feature/<componente>-<tarea>`: una rama por tarea. Ejemplos:
  - `feature/web-mapa`
  - `feature/movil-login`
  - `feature/escritorio-tabla-reportes`
  - `feature/api-modelos`

## Flujo

1. Tomar un issue del tablero y asignárselo.
2. Actualizar `develop` y crear la rama:
   ```bash
   git checkout develop
   git pull
   git checkout -b feature/web-mapa
   ```
3. Hacer commits pequeños y frecuentes.
4. Subir la rama y abrir un pull request hacia `develop`.
5. Otro integrante revisa y aprueba antes de hacer merge.

## Mensajes de commit

Formato: `tipo(componente): descripción corta`

| Tipo | Uso |
|---|---|
| `feat` | Nueva funcionalidad |
| `fix` | Corrección de un error |
| `test` | Pruebas |
| `docs` | Documentación o diagramas |
| `refactor` | Mejora de código sin cambiar el comportamiento |

Ejemplos:

```
feat(web): mostrar reportes en el mapa
fix(api): validar tamaño de la foto
test(escritorio): pruebas del servicio de reportes
docs(uml): diagrama de clases
```

## Reporte de errores

Todo error encontrado se registra como issue con la etiqueta `bug` e indicando la fase en la que se encontró
(desarrollo, pruebas o integración). Esto alimenta la métrica de defectos por fase del capítulo 2.4.

## Importante

- Cada uno hace commits desde **su propia cuenta**.
- Nunca subir el archivo `.env` ni contraseñas.
