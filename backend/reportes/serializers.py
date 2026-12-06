from rest_framework import serializers
from .models import Categoria, Estado, Prioridad, Reporte, Seguimiento

TIPOS_DE_IMAGEN_PERMITIDOS = ("image/jpeg", "image/png")
TAMANO_MAXIMO_FOTO = 5 * 1024 * 1024  # 5 MB


class CategoriaSerializer(serializers.ModelSerializer):
    class Meta:
        model = Categoria
        fields = ("id", "nombre", "descripcion")


class SeguimientoSerializer(serializers.ModelSerializer):
    usuario = serializers.CharField(source="usuario.username", read_only=True)

    class Meta:
        model = Seguimiento
        fields = (
            "id",
            "estado_anterior",
            "estado_nuevo",
            "comentario",
            "fecha_seguimiento",
            "usuario",
        )


class ReporteSerializer(serializers.ModelSerializer):
    ciudadano = serializers.CharField(source="ciudadano.username", read_only=True)
    categoria_nombre = serializers.CharField(source="categoria.nombre", read_only=True)
    estado_display = serializers.CharField(source="get_estado_display", read_only=True)

    class Meta:
        model = Reporte
        fields = (
            "id",
            "ciudadano",
            "categoria",
            "categoria_nombre",
            "estado",
            "estado_display",
            "descripcion",
            "prioridad",
            "foto",
            "latitud",
            "longitud",
            "direccion",
            "fecha_creacion",
            "fecha_actualizacion",
        )
        read_only_fields = ("estado", "prioridad", "direccion")

    # (8) validaciones
    def validate_foto(self, foto):
        if foto.size > TAMANO_MAXIMO_FOTO:
            raise serializers.ValidationError("La foto no puede pesar más de 5 MB.")
        tipo = getattr(foto, "content_type", None)
        if tipo and tipo not in TIPOS_DE_IMAGEN_PERMITIDOS:
            raise serializers.ValidationError("Solo se permiten fotos JPG o PNG.")
        return foto

    def validate_descripcion(self, descripcion):
        descripcion = descripcion.strip()
        if len(descripcion) < 10:
            raise serializers.ValidationError(
                "Describe el daño con al menos 10 caracteres."
            )
        return descripcion


class ReporteDetalleSerializer(ReporteSerializer):
    seguimientos = SeguimientoSerializer(many=True, read_only=True)

    class Meta(ReporteSerializer.Meta):
        fields = ReporteSerializer.Meta.fields + ("seguimientos",)


class CambioEstadoSerializer(serializers.Serializer):
    estado = serializers.ChoiceField(choices=Estado.choices)
    comentario = serializers.CharField(max_length=300, required=False, allow_blank=True)


class PrioridadSerializer(serializers.Serializer):
    prioridad = serializers.ChoiceField(choices=Prioridad.choices)
