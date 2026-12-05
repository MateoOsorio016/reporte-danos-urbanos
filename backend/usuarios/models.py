from django.contrib.auth.models import AbstractUser


class Usuario(AbstractUser):
    """Usuario personalizado. Se define desde el inicio porque Django no permite
    cambiar AUTH_USER_MODEL después de la primera migración.

    TODO: agregar el campo rol (CIUDADANO / ADMINISTRADOR).
    """
