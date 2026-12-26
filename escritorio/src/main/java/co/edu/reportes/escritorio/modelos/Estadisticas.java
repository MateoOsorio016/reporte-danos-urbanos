package co.edu.reportes.escritorio.modelos;

import java.util.Map;

public record Estadisticas(
        int total,
        Map<String, Integer> porEstado,
        Map<String, Integer> porCategoria,
        Double horasPromedioResolucion
) {
}