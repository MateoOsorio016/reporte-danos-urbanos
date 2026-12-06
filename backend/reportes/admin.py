from django.contrib import admin

from .models import Categoria, Reporte, Seguimiento


class SeguimientoInline(admin.TabularInline):
    model = Seguimiento
    extra = 0
    readonly_fields = [
        "usuario",
        "estado_anterior",
        "estado_nuevo",
        "comentario",
        "fecha_seguimiento",
    ]


@admin.register(Categoria)
class CategoriaAdmin(admin.ModelAdmin):
    list_display = ["id", "nombre", "descripcion"]
    search_fields = ["nombre"]


@admin.register(Reporte)
class ReporteAdmin(admin.ModelAdmin):
    list_display = ["id", "categoria", "estado", "prioridad", "ciudadano", "fecha_creacion"]
    list_filter = ["estado", "prioridad", "categoria"]
    search_fields = ["descripcion", "direccion"]
    inlines = [SeguimientoInline]


@admin.register(Seguimiento)
class SeguimientoAdmin(admin.ModelAdmin):
    list_display = [
        "id",
        "reporte",
        "estado_anterior",
        "estado_nuevo",
        "usuario",
        "fecha_seguimiento",
    ]
    list_filter = ["estado_nuevo"]
