from django.db import models
from django.core.validators import MaxValueValidator, MinValueValidator
from usuarios.models import CustomUser


class Categoria(models.Model):
    nombre = models.CharField(max_length=60, unique=True, null=False, blank=False)
    descripcion = models.CharField(max_length=200, blank=True)

    class Meta:
        verbose_name = "Categoria"
        verbose_name_plural = "Categorias"
        db_table = "categorias"
        ordering = ["id"]

    def __str__(self):
        return self.nombre


class Estado(models.TextChoices):
    PENDIENTE = "PENDIENTE", "Pendiente"
    EN_REVISION = "EN_REVISION", "En revisión"
    EN_PROCESO = "EN_PROCESO", "En proceso"
    RESUELTO = "RESUELTO", "Resuelto"
    RECHAZADO = "RECHAZADO", "Rechazado"


class Prioridad(models.TextChoices):
    BAJA = "BAJA", "Baja"
    MEDIA = "MEDIA", "Media"
    ALTA = "ALTA", "Alta"


class Reporte(models.Model):
    ciudadano = models.ForeignKey(CustomUser, on_delete=models.PROTECT, related_name="reportes")
    categoria = models.ForeignKey(Categoria, on_delete=models.PROTECT)
    estado = models.CharField(max_length=20, choices=Estado.choices, default=Estado.PENDIENTE)
    descripcion = models.CharField(max_length=500)
    prioridad = models.CharField(choices=Prioridad.choices, default=Prioridad.MEDIA, max_length=20)
    foto = models.ImageField(upload_to="images_reports/")
    latitud = models.DecimalField(
        max_digits=9,
        decimal_places=6,
        validators=[MinValueValidator(-90), MaxValueValidator(90)],
    )
    longitud = models.DecimalField(
        max_digits=9,
        decimal_places=6,
        validators=[MinValueValidator(-180), MaxValueValidator(180)],
    )
    direccion = models.CharField(max_length=200, blank=True)
    fecha_creacion = models.DateTimeField(auto_now_add=True)
    fecha_actualizacion = models.DateTimeField(auto_now=True)

    class Meta:
        verbose_name = "Reporte"
        verbose_name_plural = "Reportes"
        db_table = "reportes"
        ordering = ["id"]

    def __str__(self):
        return f"#{self.pk} {self.categoria}"


class Seguimiento(models.Model):
    usuario = models.ForeignKey(CustomUser, on_delete=models.PROTECT)
    reporte = models.ForeignKey(Reporte, on_delete=models.CASCADE, related_name="seguimientos")
    estado_anterior = models.CharField(choices=Estado.choices, max_length=20)
    estado_nuevo = models.CharField(choices=Estado.choices, max_length=20)
    comentario = models.CharField(max_length=300, blank=True)
    fecha_seguimiento = models.DateTimeField(auto_now_add=True)

    class Meta:
        verbose_name = "Seguimiento"
        verbose_name_plural = "Seguimientos"
        db_table = "seguimiento"
        ordering = ["id"]

    def __str__(self):
        return f"#{self.pk}"
