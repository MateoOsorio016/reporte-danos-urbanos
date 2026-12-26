package co.edu.reportes.escritorio.servicios;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import co.edu.reportes.escritorio.modelos.Estadisticas;
import co.edu.reportes.escritorio.sesion.SesionUsuario;

class EstadisticasServiceTest {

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

    private EstadisticasService crearServicio() {

        return new EstadisticasService(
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

    @Test
    void obtieneEstadisticasCorrectamente() throws Exception {

        servidor.createContext(
                "/reportes/estadisticas/",
                intercambio -> {

                    assertEquals(
                            "GET",
                            intercambio.getRequestMethod()
                    );

                    assertEquals(
                            "Bearer token-prueba",
                            intercambio.getRequestHeaders()
                                    .getFirst("Authorization")
                    );

                    responder(intercambio, 200, """
                            {
                              "total": 25,
                              "por_estado": {
                                "PENDIENTE": 10,
                                "RESUELTO": 8
                              },
                              "por_categoria": {
                                "Hueco en la vía": 12
                              },
                              "horas_promedio_resolucion": 36.5
                            }
                            """);
                }
        );

        Estadisticas estadisticas =
                crearServicio().obtenerEstadisticas();

        assertEquals(25, estadisticas.total());

        assertEquals(
                10,
                estadisticas.porEstado().get("PENDIENTE")
        );

        assertEquals(
                8,
                estadisticas.porEstado().get("RESUELTO")
        );

        assertEquals(
                12,
                estadisticas.porCategoria().get("Hueco en la vía")
        );

        assertEquals(
                36.5,
                estadisticas.horasPromedioResolucion(),
                0.001
        );
    }

    @Test
    void rechazaConsultaSinSesion() {

        SesionUsuario.cerrarSesion();

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().obtenerEstadisticas()
        );

        assertEquals(
                "No existe una sesión activa.",
                error.getMessage()
        );
    }

    @Test
    void rechazaSesionExpirada() {

        servidor.createContext(
                "/reportes/estadisticas/",
                intercambio -> {
                    intercambio.sendResponseHeaders(401, -1);
                    intercambio.close();
                }
        );

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().obtenerEstadisticas()
        );

        assertEquals(
                "La sesión ha expirado.",
                error.getMessage()
        );
    }

    @Test
    void rechazaUsuarioSinPermisos() {

        servidor.createContext(
                "/reportes/estadisticas/",
                intercambio -> {
                    intercambio.sendResponseHeaders(403, -1);
                    intercambio.close();
                }
        );

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().obtenerEstadisticas()
        );

        assertEquals(
                "No tienes permisos para consultar estadísticas.",
                error.getMessage()
        );
    }

    @Test
    void controlaErrorHttp500() {

        servidor.createContext(
                "/reportes/estadisticas/",
                intercambio -> {
                    intercambio.sendResponseHeaders(500, -1);
                    intercambio.close();
                }
        );

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().obtenerEstadisticas()
        );

        assertEquals(
                "Error HTTP: 500",
                error.getMessage()
        );
    }

    @Test
    void rechazaJsonInvalido() {

        servidor.createContext(
                "/reportes/estadisticas/",
                intercambio -> responder(
                        intercambio,
                        200,
                        "{json incorrecto"
                )
        );

        IOException error = assertThrows(
                IOException.class,
                () -> crearServicio().obtenerEstadisticas()
        );

        assertEquals(
                "Respuesta JSON de estadísticas inválida.",
                error.getMessage()
        );
    }

    @Test
    void aceptaPromedioNulo() throws Exception {

        servidor.createContext(
                "/reportes/estadisticas/",
                intercambio -> responder(
                        intercambio,
                        200,
                        """
                        {
                          "total": 0,
                          "por_estado": {},
                          "por_categoria": {},
                          "horas_promedio_resolucion": null
                        }
                        """
                )
        );

        Estadisticas estadisticas =
                crearServicio().obtenerEstadisticas();

        assertEquals(0, estadisticas.total());
        assertTrue(estadisticas.porEstado().isEmpty());
        assertTrue(estadisticas.porCategoria().isEmpty());
        assertNull(estadisticas.horasPromedioResolucion());
    }
}