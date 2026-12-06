from django.urls import path

from . import views

urlpatterns = [
    path("categorias/", views.CategoriaListView.as_view(), name="categorias"),
    path("reportes/", views.ReporteListCreateView.as_view(), name="reportes"),
    path("reportes/mis-reportes/", views.MisReportesView.as_view(), name="mis-reportes"),
    path("reportes/estadisticas/", views.EstadisticasView.as_view(), name="estadisticas"),
    path("reportes/<int:pk>/", views.ReporteDetailView.as_view(), name="reporte-detalle"),
    path("reportes/<int:pk>/estado/", views.CambiarEstadoView.as_view(), name="reporte-estado"),
    path(
        "reportes/<int:pk>/prioridad/",
        views.CambiarPrioridadView.as_view(),
        name="reporte-prioridad",
    ),
]
