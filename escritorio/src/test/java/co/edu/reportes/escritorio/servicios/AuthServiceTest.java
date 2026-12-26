package co.edu.reportes.escritorio.servicios;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import co.edu.reportes.escritorio.modelos.LoginResponse;

class AuthServiceTest {

    private HttpServer servidor;
    private String baseUrl;

    @BeforeEach
    void preparar() throws IOException {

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
        if (servidor != null) {
            servidor.stop(0);
        }
    }

    @Test
    void iniciaSesionCorrectamente() throws Exception {

        servidor.createContext("/auth/login/", intercambio -> {

            String respuesta = """
                    {
                      "access": "token-prueba",
                      "refresh": "refresh-prueba",
                      "usuario": {
                        "id": 1,
                        "username": "alex",
                        "email": "alex@prueba.com",
                        "rol": "ADMINISTRADOR"
                      }
                    }
                    """;

            byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);

            intercambio.getResponseHeaders().add(
                    "Content-Type",
                    "application/json"
            );

            intercambio.sendResponseHeaders(200, datos.length);

            try (var salida = intercambio.getResponseBody()) {
                salida.write(datos);
            }
        });

        AuthService servicio = new AuthService(
                HttpClient.newHttpClient(),
                baseUrl
        );

        LoginResponse respuesta = servicio.login(
                "alex",
                "password-prueba"
        );

        assertNotNull(respuesta);
        assertEquals("token-prueba", respuesta.getAccess());
        assertEquals("refresh-prueba", respuesta.getRefresh());
        assertEquals("alex", respuesta.getUsuario().getUsername());
        assertEquals("ADMINISTRADOR", respuesta.getUsuario().getRol());
    }

    @Test
    void rechazaCredencialesIncorrectas() {

        servidor.createContext("/auth/login/", intercambio -> {
            intercambio.sendResponseHeaders(401, -1);
            intercambio.close();
        });

        AuthService servicio = new AuthService(
                HttpClient.newHttpClient(),
                baseUrl
        );

        IOException error = assertThrows(
                IOException.class,
                () -> servicio.login("alex", "incorrecta")
        );

        assertEquals(
                "Usuario o contraseña incorrectos.",
                error.getMessage()
        );
    }

    @Test
    void informaErrorDelServidor() {

        servidor.createContext("/auth/login/", intercambio -> {
            intercambio.sendResponseHeaders(500, -1);
            intercambio.close();
        });

        AuthService servicio = new AuthService(
                HttpClient.newHttpClient(),
                baseUrl
        );

        IOException error = assertThrows(
                IOException.class,
                () -> servicio.login("alex", "password-prueba")
        );

        assertEquals(
                "Error de autenticación. Código HTTP: 500",
                error.getMessage()
        );
    }
}