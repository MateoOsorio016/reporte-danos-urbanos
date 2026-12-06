import requests
from django.conf import settings
from django.db import transaction

from .models import Estado, Seguimiento

TRANSICIONES_VALIDAS = {
    Estado.PENDIENTE: [Estado.EN_REVISION, Estado.RECHAZADO],
    Estado.EN_REVISION: [Estado.EN_PROCESO, Estado.RECHAZADO],
    Estado.EN_PROCESO: [Estado.RESUELTO],
    Estado.RESUELTO: [],
    Estado.RECHAZADO: [],
}


class TransicionInvalidaError(Exception):
    pass


def es_transicion_valida(estado_actual, estado_nuevo):
    return estado_nuevo in TRANSICIONES_VALIDAS.get(estado_actual, [])


@transaction.atomic
def cambiar_estado(reporte, estado_nuevo, usuario, comentario=""):
    if not es_transicion_valida(reporte.estado, estado_nuevo):
        raise TransicionInvalidaError(f"No se puede pasar de {reporte.estado} a {estado_nuevo}.")

    Seguimiento.objects.create(
        reporte=reporte,
        usuario=usuario,
        estado_anterior=reporte.estado,
        estado_nuevo=estado_nuevo,
        comentario=comentario,
    )
    reporte.estado = estado_nuevo
    reporte.save()
    return reporte


def obtener_direccion(latitud, longitud):
    if not getattr(settings, "GEOCODIFICACION_ACTIVA", False):
        return ""
    try:
        respuesta = requests.get(
            "https://nominatim.openstreetmap.org/reverse",
            params={"lat": latitud, "lon": longitud, "format": "json"},
            headers={"User-Agent": "reporte-danos-urbanos/1.0"},
            timeout=5,
        )
        respuesta.raise_for_status()
        return respuesta.json().get("display_name", "")[:200]
    except (requests.RequestException, ValueError):
        return ""
