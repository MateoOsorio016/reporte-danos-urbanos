package co.edu.reportes.movil.data.model

data class ReporteResponse(
    val count: Int,
    val total_paginas: Int,
    val pagina: Int,
    val results: List<Reporte>
)