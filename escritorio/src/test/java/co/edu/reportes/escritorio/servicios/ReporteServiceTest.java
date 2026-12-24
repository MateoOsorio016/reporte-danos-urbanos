package co.edu.reportes.escritorio.servicios;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpExchange;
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
                new InetSocketAddress("127.0.0.1", 0), 0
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

    private ReporteService crearServicio() {
        return new ReporteService(
                HttpClient.newHttpClient(),
                baseUrl
        );
    }

    private void responder(
            HttpExchange intercambio,
            int codigo,
            String contenido
    ) throws IOException {

        byte[] datos = contenido.getBytes(StandardCharsets.UTF_8);

        intercambio.getResponseHeaders().add(
                "Content-Type", "application/json"
        );

        intercambio.sendResponseHeaders(codigo, datos.length);

        try (var salida = intercambio.getResponseBody()) {
            salida.write(datos);
        }
    }

    // PRUEBAS DE CONSULTA DE REPORTES

    @Test
    void obtieneReportesRealesDelJson() throws Exception {

        servidor.createContext("/reportes/", intercambio -> {

            String token = intercambio.getRequestHeaders()
                    .getFirst("Authorization");

            if (!"Bearer token-prueba".equals(token)) {
                intercambio.sendResponseHeaders(401, -1);
                intercambio.close();
                return;
            }

            responder(intercambio, 200, """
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
                    """);
        });

        List<Reporte> reportes = crearServicio().obtenerReportes();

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

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().obtenerReportes()
        );

        assertEquals(
                "No existe una sesión activa.",
                error.getMessage()
        );
    }

    @Test
    void rechazaSesionExpirada() {

        servidor.createContext("/reportes/", intercambio -> {
            intercambio.sendResponseHeaders(401, -1);
            intercambio.close();
        });

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().obtenerReportes()
        );

        assertEquals(
                "La sesión ha expirado.",
                error.getMessage()
        );
    }

    @Test
    void rechazaUsuarioSinPermisos() {

        servidor.createContext("/reportes/", intercambio -> {
            intercambio.sendResponseHeaders(403, -1);
            intercambio.close();
        });

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().obtenerReportes()
        );

        assertEquals(
                "No tienes permisos para consultar reportes.",
                error.getMessage()
        );
    }

    @Test
    void controlaErrorHttp500() {

        servidor.createContext("/reportes/", intercambio -> {
            intercambio.sendResponseHeaders(500, -1);
            intercambio.close();
        });

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().obtenerReportes()
        );

        assertEquals(
                "Error HTTP: 500",
                error.getMessage()
        );
    }

    @Test
    void rechazaJsonInvalido() {

        servidor.createContext("/reportes/", intercambio ->
                responder(intercambio, 200, "{json incorrecto")
        );

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().obtenerReportes()
        );

        assertEquals(
                "Respuesta JSON inválida.",
                error.getMessage()
        );
    }

    @Test
    void devuelveListaVacia() throws Exception {

        servidor.createContext("/reportes/", intercambio ->
                responder(intercambio, 200, """
                        {
                          "total_paginas": 0,
                          "results": []
                        }
                        """)
        );

        List<Reporte> reportes = crearServicio().obtenerReportes();

        assertTrue(reportes.isEmpty());
    }

    @Test
    void obtieneReportesDeVariasPaginas() throws Exception {

        AtomicInteger peticiones = new AtomicInteger();

        servidor.createContext("/reportes/", intercambio -> {

            peticiones.incrementAndGet();

            String consulta = intercambio.getRequestURI().getQuery();

            int pagina = Integer.parseInt(
                    consulta.replace("page=", "")
            );

            responder(intercambio, 200, """
                    {
                      "total_paginas": 2,
                      "results": [
                        {
                          "id": %d,
                          "ciudadano": "alex",
                          "categoria_nombre": "Vías",
                          "descripcion": "Daño urbano",
                          "estado": "PENDIENTE",
                          "prioridad": "MEDIA"
                        }
                      ]
                    }
                    """.formatted(pagina));
        });

        List<Reporte> reportes = crearServicio().obtenerReportes();

        assertEquals(2, reportes.size());
        assertEquals(1, reportes.get(0).getId());
        assertEquals(2, reportes.get(1).getId());
        assertEquals(2, peticiones.get());
    }

    // PRUEBAS DE CAMBIO DE ESTADO

    @Test
    void cambiaEstadoCorrectamente() throws Exception {

        AtomicInteger peticiones = new AtomicInteger();

        servidor.createContext("/reportes/15/estado/", intercambio -> {

            peticiones.incrementAndGet();

            String metodo = intercambio.getRequestMethod();
            String token = intercambio.getRequestHeaders()
                    .getFirst("Authorization");

            String cuerpo = new String(
                    intercambio.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            if (!"PATCH".equals(metodo)
                    || !"Bearer token-prueba".equals(token)
                    || !cuerpo.contains("\"estado\":\"EN_REVISION\"")
                    || !cuerpo.contains("\"comentario\":\"En revisión\"")) {

                responder(intercambio, 400, "{}");
                return;
            }

            responder(intercambio, 200, "{}");
        });

        assertDoesNotThrow(() ->
                crearServicio().cambiarEstado(
                        15, "EN_REVISION", "En revisión"
                )
        );

        assertEquals(1, peticiones.get());
    }

    @Test
    void rechazaCambioSinSesion() {

        SesionUsuario.cerrarSesion();

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().cambiarEstado(
                        15, "EN_REVISION", ""
                )
        );

        assertEquals(
                "No existe una sesión activa.",
                error.getMessage()
        );
    }

    @Test
    void rechazaCambioEstadoInvalido() {

        servidor.createContext("/reportes/15/estado/", intercambio -> {
            intercambio.sendResponseHeaders(400, -1);
            intercambio.close();
        });

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().cambiarEstado(
                        15, "RESUELTO", ""
                )
        );

        assertEquals(
                "El cambio de estado no es válido.",
                error.getMessage()
        );
    }

    @Test
    void rechazaCambioConSesionExpirada() {

        servidor.createContext("/reportes/15/estado/", intercambio -> {
            intercambio.sendResponseHeaders(401, -1);
            intercambio.close();
        });

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().cambiarEstado(
                        15, "EN_REVISION", ""
                )
        );

        assertEquals(
                "La sesión ha expirado.",
                error.getMessage()
        );
    }

    @Test
    void rechazaCambioSinPermisos() {

        servidor.createContext("/reportes/15/estado/", intercambio -> {
            intercambio.sendResponseHeaders(403, -1);
            intercambio.close();
        });

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().cambiarEstado(
                        15, "EN_REVISION", ""
                )
        );

        assertEquals(
                "No tienes permisos para modificar reportes.",
                error.getMessage()
        );
    }

    @Test
    void rechazaCambioReporteInexistente() {

        servidor.createContext("/reportes/15/estado/", intercambio -> {
            intercambio.sendResponseHeaders(404, -1);
            intercambio.close();
        });

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().cambiarEstado(
                        15, "EN_REVISION", ""
                )
        );

        assertEquals(
                "El reporte no existe.",
                error.getMessage()
        );
    }
}