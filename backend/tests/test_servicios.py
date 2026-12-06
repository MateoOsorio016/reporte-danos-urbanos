import pytest

from reportes.models import Estado
from reportes.servicios import (
    TransicionInvalidaError,
    cambiar_estado,
    es_transicion_valida,
    obtener_direccion,
)


@pytest.mark.parametrize(
    "actual, nuevo, esperado",
    [
        (Estado.PENDIENTE, Estado.EN_REVISION, True),
        (Estado.PENDIENTE, Estado.RECHAZADO, True),
        (Estado.EN_REVISION, Estado.EN_PROCESO, True),
        (Estado.EN_REVISION, Estado.RECHAZADO, True),
        (Estado.EN_PROCESO, Estado.RESUELTO, True),
        (Estado.PENDIENTE, Estado.RESUELTO, False),
        (Estado.PENDIENTE, Estado.EN_PROCESO, False),
        (Estado.EN_PROCESO, Estado.RECHAZADO, False),
        (Estado.RESUELTO, Estado.PENDIENTE, False),
        (Estado.RECHAZADO, Estado.EN_REVISION, False),
    ],
)
def test_transiciones_de_estado(actual, nuevo, esperado):
    assert es_transicion_valida(actual, nuevo) is esperado


def test_cambiar_estado_crea_seguimiento(reporte, administrador):
    cambiar_estado(reporte, Estado.EN_REVISION, administrador, "Revisando")

    reporte.refresh_from_db()
    seguimiento = reporte.seguimientos.get()
    assert reporte.estado == Estado.EN_REVISION
    assert seguimiento.estado_anterior == Estado.PENDIENTE
    assert seguimiento.estado_nuevo == Estado.EN_REVISION
    assert seguimiento.usuario == administrador
    assert seguimiento.comentario == "Revisando"


def test_cambiar_estado_invalido_no_modifica_nada(reporte, administrador):
    with pytest.raises(TransicionInvalidaError):
        cambiar_estado(reporte, Estado.RESUELTO, administrador)

    reporte.refresh_from_db()
    assert reporte.estado == Estado.PENDIENTE
    assert reporte.seguimientos.count() == 0


def test_flujo_completo_hasta_resuelto(reporte, administrador):
    for estado in [Estado.EN_REVISION, Estado.EN_PROCESO, Estado.RESUELTO]:
        cambiar_estado(reporte, estado, administrador)

    reporte.refresh_from_db()
    assert reporte.estado == Estado.RESUELTO
    assert reporte.seguimientos.count() == 3


def test_direccion_vacia_si_geocodificacion_apagada(settings):
    settings.GEOCODIFICACION_ACTIVA = False
    assert obtener_direccion(6.24, -75.58) == ""


def test_direccion_desde_nominatim(settings, monkeypatch):
    settings.GEOCODIFICACION_ACTIVA = True

    class RespuestaFalsa:
        def raise_for_status(self):
            pass

        def json(self):
            return {"display_name": "Carrera 70, Medellín"}

    monkeypatch.setattr("reportes.servicios.requests.get", lambda *a, **k: RespuestaFalsa())
    assert obtener_direccion(6.24, -75.58) == "Carrera 70, Medellín"


def test_direccion_vacia_si_nominatim_falla(settings, monkeypatch):
    import requests

    settings.GEOCODIFICACION_ACTIVA = True

    def fallar(*args, **kwargs):
        raise requests.ConnectionError()

    monkeypatch.setattr("reportes.servicios.requests.get", fallar)
    assert obtener_direccion(6.24, -75.58) == ""
