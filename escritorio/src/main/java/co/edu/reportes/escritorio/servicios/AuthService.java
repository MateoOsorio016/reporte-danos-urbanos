package co.edu.reportes.escritorio.servicios;

import co.edu.reportes.escritorio.config.ApiConfig;
import co.edu.reportes.escritorio.modelos.LoginResponse;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class AuthService {

    private final HttpClient cliente;
    private final Gson gson;
    private final String baseUrl;

    public AuthService() {
        this(
                HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(10))
                        .build(),
                ApiConfig.BASE_URL
        );
    }

    AuthService(HttpClient cliente, String baseUrl) {
        this.cliente = cliente;
        this.baseUrl = baseUrl;
        this.gson = new Gson();
    }

    public LoginResponse login(String username, String password)
            throws IOException, InterruptedException {

        String url = baseUrl + "/auth/login/";

        String json = gson.toJson(
                new Credenciales(username, password)
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        json,
                        StandardCharsets.UTF_8
                ))
                .build();

        HttpResponse<String> response = cliente.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() == 200) {
            return gson.fromJson(
                    response.body(),
                    LoginResponse.class
            );
        }

        if (response.statusCode() == 401) {
            throw new IOException(
                    "Usuario o contraseña incorrectos."
            );
        }

        throw new IOException(
                "Error de autenticación. Código HTTP: "
                + response.statusCode()
        );
    }

    private record Credenciales(
            String username,
            String password
    ) {
    }
}