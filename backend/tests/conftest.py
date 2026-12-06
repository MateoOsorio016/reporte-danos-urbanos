import io

import pytest
from django.core.files.uploadedfile import SimpleUploadedFile
from PIL import Image
from rest_framework.test import APIClient

from reportes.models import Categoria, Reporte
from usuarios.models import CustomUser


@pytest.fixture(autouse=True)
def media_temporal(settings, tmp_path):
    settings.MEDIA_ROOT = tmp_path


@pytest.fixture
def cliente():
    return APIClient()


@pytest.fixture
def ciudadano(db):
    return CustomUser.objects.create_user(
        username="ciudadano", email="ciudadano@correo.com", password="ClaveSegura123*"
    )


@pytest.fixture
def administrador(db):
    return CustomUser.objects.create_user(
        username="admin",
        email="admin@correo.com",
        password="ClaveSegura123*",
        rol=CustomUser.Rol.ADMINISTRADOR,
    )


@pytest.fixture
def categoria(db):
    return Categoria.objects.create(nombre="Hueco en la vía")


def crear_foto(nombre="foto.jpg", formato="JPEG", tipo="image/jpeg"):
    buffer = io.BytesIO()
    Image.new("RGB", (50, 50), "gray").save(buffer, format=formato)
    return SimpleUploadedFile(nombre, buffer.getvalue(), content_type=tipo)


@pytest.fixture
def reporte(ciudadano, categoria):
    return Reporte.objects.create(
        ciudadano=ciudadano,
        categoria=categoria,
        descripcion="Hueco grande frente a la tienda",
        foto=crear_foto(),
        latitud="6.244203",
        longitud="-75.581212",
    )
