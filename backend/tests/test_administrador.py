from datetime import timedelta

import pytest

from reportes.models import Estado, Reporte

URL = "/api/reportes/"


@pytest.mark.django_db
class TestCambiarEstado:
    def test_admin_cambia_estado(self, cliente, administrador, reporte):
        cliente.force_authenticate(administrador)
        respuesta = cliente.patch(
            f"{URL}{reporte.id}/estado/",
            {"estado": "EN_REVISION", "comentario": "Se envía cuadrilla"},
            format="json",
        )

        assert respuesta.status_code == 200
        assert respuesta.data["estado"] == "EN_REVISION"
        assert respuesta.data["seguimientos"][0]["usuario"] == "admin"

    def test_transicion_invalida(self, cliente, administrador, reporte):
        cliente.force_authenticate(administrador)
        respuesta = cliente.patch(
            f"{URL}{reporte.id}/estado/", {"estado": "RESUELTO"}, format="json"
        )

        assert respuesta.status_code == 400
        reporte.refresh_from_db()
        assert reporte.estado == Estado.PENDIENTE

    def test_estado_que_no_existe(self, cliente, administrador, reporte):
        cliente.force_authenticate(administrador)
        respuesta = cliente.patch(
            f"{URL}{reporte.id}/estado/", {"estado": "ARCHIVADO"}, format="json"
        )
        assert respuesta.status_code == 400

    def test_ciudadano_no_puede_cambiar_estado(self, cliente, ciudadano, reporte):
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.patch(
            f"{URL}{reporte.id}/estado/", {"estado": "EN_REVISION"}, format="json"
        )
        assert respuesta.status_code == 403

    def test_sin_token_no_puede_cambiar_estado(self, cliente, reporte):
        respuesta = cliente.patch(
            f"{URL}{reporte.id}/estado/", {"estado": "EN_REVISION"}, format="json"
        )
        assert respuesta.status_code == 401

    def test_reporte_inexistente(self, cliente, administrador, db):
        cliente.force_authenticate(administrador)
        respuesta = cliente.patch(f"{URL}999/estado/", {"estado": "EN_REVISION"}, format="json")
        assert respuesta.status_code == 404

    def test_superusuario_es_administrador(self, cliente, reporte, django_user_model):
        superusuario = django_user_model.objects.create_superuser(
            username="root", email="root@correo.com", password="ClaveSegura123*"
        )
        cliente.force_authenticate(superusuario)
        respuesta = cliente.patch(
            f"{URL}{reporte.id}/estado/", {"estado": "EN_REVISION"}, format="json"
        )
        assert respuesta.status_code == 200


@pytest.mark.django_db
class TestCambiarPrioridad:
    def test_admin_cambia_prioridad(self, cliente, administrador, reporte):
        cliente.force_authenticate(administrador)
        respuesta = cliente.patch(
            f"{URL}{reporte.id}/prioridad/", {"prioridad": "ALTA"}, format="json"
        )

        assert respuesta.status_code == 200
        assert respuesta.data["prioridad"] == "ALTA"

    def test_prioridad_invalida(self, cliente, administrador, reporte):
        cliente.force_authenticate(administrador)
        respuesta = cliente.patch(
            f"{URL}{reporte.id}/prioridad/", {"prioridad": "URGENTE"}, format="json"
        )
        assert respuesta.status_code == 400

    def test_ciudadano_no_puede_cambiar_prioridad(self, cliente, ciudadano, reporte):
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.patch(
            f"{URL}{reporte.id}/prioridad/", {"prioridad": "ALTA"}, format="json"
        )
        assert respuesta.status_code == 403


@pytest.mark.django_db
class TestEstadisticas:
    def test_estadisticas(self, cliente, administrador, reporte):
        cliente.force_authenticate(administrador)
        respuesta = cliente.get(f"{URL}estadisticas/")

        assert respuesta.status_code == 200
        assert respuesta.data["total"] == 1
        assert respuesta.data["por_estado"] == {"PENDIENTE": 1}
        assert respuesta.data["por_categoria"] == {"Hueco en la vía": 1}
        assert respuesta.data["horas_promedio_resolucion"] is None

    def test_promedio_de_resolucion(self, cliente, administrador, reporte):
        Reporte.objects.filter(pk=reporte.pk).update(
            estado=Estado.RESUELTO,
            fecha_actualizacion=reporte.fecha_creacion + timedelta(hours=2),
        )
        cliente.force_authenticate(administrador)
        respuesta = cliente.get(f"{URL}estadisticas/")

        assert respuesta.data["horas_promedio_resolucion"] == 2.0

    def test_ciudadano_no_ve_estadisticas(self, cliente, ciudadano):
        cliente.force_authenticate(ciudadano)
        assert cliente.get(f"{URL}estadisticas/").status_code == 403
