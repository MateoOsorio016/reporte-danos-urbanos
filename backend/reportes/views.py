from django.core.paginator import Paginator
from django.db.models import Avg, Count, DurationField, ExpressionWrapper, F
from django.shortcuts import get_object_or_404
from rest_framework import status
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from rest_framework.views import APIView

from .models import Categoria, Estado, Reporte
from .permissions import EsAdministrador
from .serializers import (
    CambioEstadoSerializer,
    CategoriaSerializer,
    PrioridadSerializer,
    ReporteDetalleSerializer,
    ReporteSerializer,
)
from .servicios import TransicionInvalidaError, cambiar_estado, obtener_direccion

REPORTES_POR_PAGINA = 20


def consultar_reportes():
    return Reporte.objects.select_related("categoria", "ciudadano").order_by("-fecha_creacion")


def reportes_visibles(usuario):
    reportes = consultar_reportes()
    if usuario.es_administrador:
        return reportes
    return reportes.filter(ciudadano=usuario)


def paginar_reportes(request, reportes):
    paginador = Paginator(reportes, REPORTES_POR_PAGINA)
    pagina = paginador.get_page(request.query_params.get("page"))
    serializer = ReporteSerializer(pagina.object_list, many=True, context={"request": request})
    return Response(
        {
            "count": paginador.count,
            "total_paginas": paginador.num_pages,
            "pagina": pagina.number,
            "results": serializer.data,
        }
    )


class CategoriaListView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        categorias = Categoria.objects.all()
        serializer = CategoriaSerializer(categorias, many=True)
        return Response(serializer.data)


class ReporteListCreateView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        reportes = reportes_visibles(request.user)

        for filtro in ["estado", "categoria", "prioridad"]:
            valor = request.query_params.get(filtro)
            if valor:
                reportes = reportes.filter(**{filtro: valor})

        return paginar_reportes(request, reportes)

    def post(self, request):
        serializer = ReporteSerializer(data=request.data, context={"request": request})
        serializer.is_valid(raise_exception=True)

        datos = serializer.validated_data
        direccion = obtener_direccion(datos["latitud"], datos["longitud"])
        serializer.save(ciudadano=request.user, direccion=direccion)
        return Response(serializer.data, status=status.HTTP_201_CREATED)


class ReporteDetailView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request, pk):
        reporte = get_object_or_404(reportes_visibles(request.user), pk=pk)
        serializer = ReporteDetalleSerializer(reporte, context={"request": request})
        return Response(serializer.data)


class MisReportesView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        reportes = consultar_reportes().filter(ciudadano=request.user)
        return paginar_reportes(request, reportes)


class CambiarEstadoView(APIView):
    permission_classes = [EsAdministrador]

    def patch(self, request, pk):
        reporte = get_object_or_404(Reporte, pk=pk)
        serializer = CambioEstadoSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)

        try:
            cambiar_estado(
                reporte,
                serializer.validated_data["estado"],
                request.user,
                serializer.validated_data.get("comentario", ""),
            )
        except TransicionInvalidaError as error:
            return Response({"detail": str(error)}, status=status.HTTP_400_BAD_REQUEST)

        return Response(ReporteDetalleSerializer(reporte, context={"request": request}).data)


class CambiarPrioridadView(APIView):
    permission_classes = [EsAdministrador]

    def patch(self, request, pk):
        reporte = get_object_or_404(Reporte, pk=pk)
        serializer = PrioridadSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)

        reporte.prioridad = serializer.validated_data["prioridad"]
        reporte.save()
        return Response(ReporteSerializer(reporte, context={"request": request}).data)


class EstadisticasView(APIView):
    permission_classes = [EsAdministrador]

    def get(self, request):
        por_estado = Reporte.objects.values("estado").annotate(total=Count("id"))
        por_categoria = Reporte.objects.values("categoria__nombre").annotate(total=Count("id"))
        duracion = ExpressionWrapper(
            F("fecha_actualizacion") - F("fecha_creacion"), output_field=DurationField()
        )
        promedio = (
            Reporte.objects.filter(estado=Estado.RESUELTO)
            .annotate(duracion=duracion)
            .aggregate(promedio=Avg("duracion"))["promedio"]
        )

        return Response(
            {
                "total": Reporte.objects.count(),
                "por_estado": {item["estado"]: item["total"] for item in por_estado},
                "por_categoria": {
                    item["categoria__nombre"]: item["total"] for item in por_categoria
                },
                "horas_promedio_resolucion": (
                    round(promedio.total_seconds() / 3600, 1) if promedio is not None else None
                ),
            }
        )
