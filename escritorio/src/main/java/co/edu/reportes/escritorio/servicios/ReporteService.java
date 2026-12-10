package co.edu.reportes.escritorio.servicios;

import java.util.ArrayList;
import java.util.List;

import co.edu.reportes.escritorio.modelos.Reporte;

public class ReporteService {

    public List<Reporte> obtenerReportes() {

        List<Reporte> reportes = new ArrayList<>();

        reportes.add(
                new Reporte(
                        1,
                        "Juan Perez",
                        "Hueco",
                        "Hueco grande en la vía",
                        "PENDIENTE",
                        "ALTA"));

        reportes.add(
                new Reporte(
                        2,
                        "Maria Gomez",
                        "Alumbrado",
                        "Poste sin luz",
                        "EN_PROCESO",
                        "MEDIA"));

        return reportes;
    }
}