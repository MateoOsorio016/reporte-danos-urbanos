package co.edu.reportes.escritorio.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.Test;

import co.edu.reportes.escritorio.modelos.Reporte;

class ReporteServiceTest {

    @Test
    void devuelveLosReportesConSusDatos() {
        List<Reporte> reportes = new ReporteService().obtenerReportes();

        assertFalse(reportes.isEmpty());
        Reporte primero = reportes.get(0);
        assertEquals(1, primero.getId());
        assertEquals("Juan Perez", primero.getCiudadano());
        assertEquals("Hueco", primero.getCategoriaNombre());
        assertEquals("Hueco grande en la vía", primero.getDescripcion());
        assertEquals("PENDIENTE", primero.getEstado());
        assertEquals("ALTA", primero.getPrioridad());
    }
}
