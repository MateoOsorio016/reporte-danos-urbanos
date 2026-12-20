import pytest

from reportes.models import Estado, Reporte
from usuarios.models import CustomUser

from .conftest import crear_foto

URL = "/api/reportes/"


def crear_reporte(ciudadano, categoria):
    return Reporte.objects.create(
        ciudadano=ciudadano,
        categoria=categoria,
        descripcion="Reporte de prueba",
        foto="reportes/foto.jpg",
        latitud="6.2",
        longitud="-75.5",
    )


def datos_reporte(categoria, **cambios):
    datos = {
        "categoria": categoria.id,
        "descripcion": "Hueco grande en el carril derecho",
        "latitud": "6.244203",
        "longitud": "-75.581212",
        "foto": crear_foto(),
    }
    datos.update(cambios)
    return datos


@pytest.mark.django_db
class TestCrearReporte:
    def test_ciudadano_crea_reporte(self, cliente, ciudadano, categoria):
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.post(URL, datos_reporte(categoria), format="multipart")

        assert respuesta.status_code == 201
        assert respuesta.data["estado"] == Estado.PENDIENTE
        assert respuesta.data["ciudadano"] == "ciudadano"
        assert respuesta.data["categoria_nombre"] == "Hueco en la vía"

    def test_sin_token_no_puede_crear(self, cliente, categoria):
        respuesta = cliente.post(URL, datos_reporte(categoria), format="multipart")
        assert respuesta.status_code == 401
        assert Reporte.objects.count() == 0

    def test_sin_foto(self, cliente, ciudadano, categoria):
        cliente.force_authenticate(ciudadano)
        datos = datos_reporte(categoria)
        datos.pop("foto")
        respuesta = cliente.post(URL, datos, format="multipart")

        assert respuesta.status_code == 400
        assert "foto" in respuesta.data

    def test_foto_con_formato_no_permitido(self, cliente, ciudadano, categoria):
        cliente.force_authenticate(ciudadano)
        foto = crear_foto("foto.gif", "GIF", "image/gif")
        respuesta = cliente.post(URL, datos_reporte(categoria, foto=foto), format="multipart")

        assert respuesta.status_code == 400
        assert "foto" in respuesta.data

    def test_foto_muy_pesada(self, cliente, ciudadano, categoria, monkeypatch):
        monkeypatch.setattr("reportes.serializers.TAMANO_MAXIMO_FOTO", 10)
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.post(URL, datos_reporte(categoria), format="multipart")

        assert respuesta.status_code == 400
        assert "foto" in respuesta.data

    @pytest.mark.parametrize(
        "campo, valor",
        [("latitud", "95"), ("latitud", "-91"), ("longitud", "181"), ("longitud", "-200")],
    )
    def test_coordenadas_fuera_de_rango(self, cliente, ciudadano, categoria, campo, valor):
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.post(
            URL, datos_reporte(categoria, **{campo: valor}), format="multipart"
        )

        assert respuesta.status_code == 400
        assert campo in respuesta.data

    def test_descripcion_muy_corta(self, cliente, ciudadano, categoria):
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.post(
            URL, datos_reporte(categoria, descripcion="   hueco   "), format="multipart"
        )

        assert respuesta.status_code == 400
        assert "descripcion" in respuesta.data

    def test_categoria_inexistente(self, cliente, ciudadano, categoria):
        cliente.force_authenticate(ciudadano)
        datos = datos_reporte(categoria)
        datos["categoria"] = 999
        respuesta = cliente.post(URL, datos, format="multipart")

        assert respuesta.status_code == 400
        assert "categoria" in respuesta.data

    def test_ciudadano_no_puede_fijar_estado_ni_prioridad(self, cliente, ciudadano, categoria):
        cliente.force_authenticate(ciudadano)
        datos = datos_reporte(categoria, estado="RESUELTO", prioridad="ALTA")
        respuesta = cliente.post(URL, datos, format="multipart")

        assert respuesta.status_code == 201
        assert respuesta.data["estado"] == "PENDIENTE"
        assert respuesta.data["prioridad"] == "MEDIA"


@pytest.mark.django_db
class TestConsultarReportes:
    def test_listado_requiere_token(self, cliente, reporte):
        assert cliente.get(URL).status_code == 401

    def test_detalle_requiere_token(self, cliente, reporte):
        assert cliente.get(f"{URL}{reporte.id}/").status_code == 401

    def test_ciudadano_solo_ve_sus_reportes(self, cliente, reporte, categoria):
        otro = CustomUser.objects.create_user(
            username="otro", email="otro@correo.com", password="ClaveSegura123*"
        )
        crear_reporte(otro, categoria)
        cliente.force_authenticate(otro)
        respuesta = cliente.get(URL).data

        assert respuesta["count"] == 1
        assert respuesta["results"][0]["ciudadano"] == "otro"

    def test_ciudadano_no_ve_detalle_de_otro(self, cliente, reporte):
        otro = CustomUser.objects.create_user(
            username="otro", email="otro@correo.com", password="ClaveSegura123*"
        )
        cliente.force_authenticate(otro)
        assert cliente.get(f"{URL}{reporte.id}/").status_code == 404

    def test_ciudadano_ve_detalle_propio(self, cliente, ciudadano, reporte):
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.get(f"{URL}{reporte.id}/")

        assert respuesta.status_code == 200
        assert respuesta.data["seguimientos"] == []

    def test_admin_ve_todos(self, cliente, administrador, reporte, categoria):
        otro = CustomUser.objects.create_user(
            username="otro", email="otro@correo.com", password="ClaveSegura123*"
        )
        crear_reporte(otro, categoria)
        cliente.force_authenticate(administrador)

        assert cliente.get(URL).data["count"] == 2
        assert cliente.get(f"{URL}{reporte.id}/").status_code == 200

    def test_filtro_por_estado(self, cliente, administrador, reporte):
        cliente.force_authenticate(administrador)
        assert cliente.get(URL, {"estado": "PENDIENTE"}).data["count"] == 1
        assert cliente.get(URL, {"estado": "RESUELTO"}).data["count"] == 0

    def test_filtro_por_categoria(self, cliente, administrador, reporte, categoria):
        cliente.force_authenticate(administrador)
        assert cliente.get(URL, {"categoria": categoria.id}).data["count"] == 1

    def test_paginacion(self, cliente, administrador, ciudadano, categoria):
        for _ in range(25):
            crear_reporte(ciudadano, categoria)
        cliente.force_authenticate(administrador)

        primera = cliente.get(URL).data
        segunda = cliente.get(URL, {"page": 2}).data

        tercera = cliente.get(URL, {"page": 3}).data

        assert primera["count"] == 25
        assert primera["total_paginas"] == 3
        assert len(primera["results"]) == 10
        assert segunda["pagina"] == 2
        assert len(segunda["results"]) == 10
        assert len(tercera["results"]) == 5

    def test_pagina_invalida_devuelve_la_primera(self, cliente, administrador, reporte):
        cliente.force_authenticate(administrador)
        assert cliente.get(URL, {"page": "abc"}).data["pagina"] == 1

    def test_detalle_inexistente(self, cliente, administrador):
        cliente.force_authenticate(administrador)
        assert cliente.get(f"{URL}999/").status_code == 404

    def test_mis_reportes_requiere_token(self, cliente, db):
        assert cliente.get(f"{URL}mis-reportes/").status_code == 401

    def test_mis_reportes_solo_del_usuario(self, cliente, reporte, ciudadano, administrador):
        cliente.force_authenticate(ciudadano)
        assert cliente.get(f"{URL}mis-reportes/").data["count"] == 1

        cliente.force_authenticate(administrador)
        assert cliente.get(f"{URL}mis-reportes/").data["count"] == 0

    def test_no_se_puede_editar_ni_borrar(self, cliente, administrador, reporte):
        cliente.force_authenticate(administrador)
        assert cliente.put(f"{URL}{reporte.id}/", {}, format="json").status_code == 405
        assert cliente.delete(f"{URL}{reporte.id}/").status_code == 405


@pytest.mark.django_db
def test_texto_de_los_modelos(reporte, administrador, categoria):
    seguimiento = reporte.seguimientos.create(
        usuario=administrador, estado_anterior="PENDIENTE", estado_nuevo="EN_REVISION"
    )

    assert str(categoria) == "Hueco en la vía"
    assert str(reporte) == f"#{reporte.id} Hueco en la vía"
    assert str(seguimiento) == f"#{seguimiento.id}"


@pytest.mark.django_db
def test_categorias_requieren_token(cliente, categoria):
    assert cliente.get("/api/categorias/").status_code == 401


@pytest.mark.django_db
def test_ciudadano_ve_categorias(cliente, ciudadano, categoria):
    cliente.force_authenticate(ciudadano)
    respuesta = cliente.get("/api/categorias/")

    assert respuesta.status_code == 200
    assert respuesta.data[0]["nombre"] == "Hueco en la vía"
