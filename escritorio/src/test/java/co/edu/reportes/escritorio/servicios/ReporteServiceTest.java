package co.edu.reportes.escritorio.servicios;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import co.edu.reportes.escritorio.modelos.Reporte;
import co.edu.reportes.escritorio.sesion.SesionUsuario;

class ReporteServiceTest {

    private HttpServer servidor;
    private String baseUrl;

    @BeforeEach
    void preparar() throws IOException {

        SesionUsuario.iniciar("token-prueba", "admin");

        servidor = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0),
                0
        );

        servidor.start();

        baseUrl = "http://127.0.0.1:"
                + servidor.getAddress().getPort();
    }

    @AfterEach
    void limpiar() {
        SesionUsuario.cerrarSesion();

        if (servidor != null) {
            servidor.stop(0);
        }
    }

    @Test
    void obtieneReportesRealesDelJson() throws Exception {

        servidor.createContext("/reportes/", intercambio -> {

            String token = intercambio.getRequestHeaders()
                    .getFirst("Authorization");

            String respuesta;

            if (!"Bearer token-prueba".equals(token)) {
                intercambio.sendResponseHeaders(401, -1);
                intercambio.close();
                return;
            }

            respuesta = """
                    {
                      "count": 1,
                      "total_paginas": 1,
                      "pagina": 1,
                      "results": [
                        {
                          "id": 15,
                          "ciudadano": "alex",
                          "categoria_nombre": "Alumbrado",
                          "descripcion": "Poste sin iluminación",
                          "estado": "PENDIENTE",
                          "prioridad": "MEDIA"
                        }
                      ]
                    }
                    """;

            byte[] datos = respuesta.getBytes(
                    java.nio.charset.StandardCharsets.UTF_8
            );

            intercambio.getResponseHeaders().add(
                    "Content-Type",
                    "application/json"
            );

            intercambio.sendResponseHeaders(200, datos.length);

            try (var salida = intercambio.getResponseBody()) {
                salida.write(datos);
            }
        });

        ReporteService servicio = new ReporteService(
                HttpClient.newHttpClient(),
                baseUrl
        );

        List<Reporte> reportes = servicio.obtenerReportes();

        assertEquals(1, reportes.size());

        Reporte primero = reportes.get(0);

        assertEquals(15, primero.getId());
        assertEquals("alex", primero.getCiudadano());
        assertEquals("Alumbrado", primero.getCategoriaNombre());
        assertEquals("Poste sin iluminación", primero.getDescripcion());
        assertEquals("PENDIENTE", primero.getEstado());
        assertEquals("MEDIA", primero.getPrioridad());
    }

    @Test
    void rechazaConsultaSinSesion() {

        SesionUsuario.cerrarSesion();

        ReporteService servicio = new ReporteService(
                HttpClient.newHttpClient(),
                baseUrl
        );

        IOException error = assertThrows(
                IOException.class,
                servicio::obtenerReportes
        );

        assertEquals(
                "No existe una sesión activa.",
                error.getMessage()
        );
    }
}