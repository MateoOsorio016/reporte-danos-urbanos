from django.contrib.auth.models import AbstractUser
from django.db import models


class CustomUser(AbstractUser):
    """Usuario del sistema: ciudadano que reporta o administrador que gestiona.

    Hereda de AbstractUser: username, email, password, first_name,
    last_name, date_joined, is_active, etc. ya vienen incluidos.
    """

    class Rol(models.TextChoices):
        CIUDADANO = "CIUDADANO", "Ciudadano"
        ADMINISTRADOR = "ADMINISTRADOR", "Administrador"

    rol = models.CharField(max_length=20, choices=Rol.choices, default=Rol.CIUDADANO)
    telefono = models.CharField(max_length=15, blank=True)

    REQUIRED_FIELDS = ["email"]

    class Meta:
        verbose_name = "Usuario"
        verbose_name_plural = "Usuarios"
        db_table = "usuarios"
        ordering = ["id"]

    @property
    def es_administrador(self) -> bool:
        return self.rol == self.Rol.ADMINISTRADOR or self.is_superuser

    def __str__(self) -> str:
        return self.username
