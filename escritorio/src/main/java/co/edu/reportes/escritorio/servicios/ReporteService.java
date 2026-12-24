package co.edu.reportes.escritorio.servicios;

import co.edu.reportes.escritorio.config.ApiConfig;
import co.edu.reportes.escritorio.modelos.Reporte;
import co.edu.reportes.escritorio.sesion.SesionUsuario;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ReporteService {

    private final HttpClient cliente;
    private final String baseUrl;

    public ReporteService() {
        this(
                HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(10))
                        .build(),
                ApiConfig.BASE_URL
        );
    }

    ReporteService(HttpClient cliente, String baseUrl) {
        this.cliente = cliente;
        this.baseUrl = baseUrl;
    }

    public List<Reporte> obtenerReportes()
            throws IOException, InterruptedException {

        String token = SesionUsuario.getAccessToken();

        if (token == null || token.isBlank()) {
            throw new IOException(
                    "No existe una sesión activa."
            );
        }

        List<Reporte> reportes = new ArrayList<>();

        int pagina = 1;
        int totalPaginas;

        do {
            HttpRequest solicitud = HttpRequest.newBuilder()
                    .uri(URI.create(
                            baseUrl + "/reportes/?page=" + pagina
                    ))
                    .timeout(Duration.ofSeconds(20))
                    .header("Authorization", "Bearer " + token)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(
                    solicitud,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (respuesta.statusCode() == 401) {
                throw new IOException(
                        "La sesión ha expirado."
                );
            }

            if (respuesta.statusCode() == 403) {
                throw new IOException(
                        "No tienes permisos para consultar reportes."
                );
            }

            if (respuesta.statusCode() != 200) {
                throw new IOException(
                        "Error HTTP: " + respuesta.statusCode()
                );
            }

            try {
                JsonObject json = JsonParser.parseString(
                        respuesta.body()
                ).getAsJsonObject();

                totalPaginas = json.get(
                        "total_paginas"
                ).getAsInt();

                JsonArray resultados = json.getAsJsonArray(
                        "results"
                );

                for (var elemento : resultados) {
                    JsonObject dato = elemento.getAsJsonObject();

                    reportes.add(new Reporte(
                            dato.get("id").getAsInt(),
                            dato.get("ciudadano").getAsString(),
                            dato.get("categoria_nombre").getAsString(),
                            dato.get("descripcion").getAsString(),
                            dato.get("estado").getAsString(),
                            dato.get("prioridad").getAsString()
                    ));
                }

            } catch (RuntimeException e) {
                throw new IOException(
                        "Respuesta JSON inválida.",
                        e
                );
            }

            pagina++;

        } while (pagina <= totalPaginas);

        return reportes;
    }
}