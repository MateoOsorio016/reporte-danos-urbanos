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
            throw new IOException("No existe una sesión activa.");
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
                throw new IOException("La sesión ha expirado.");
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
                        "Respuesta JSON inválida.", e
                );
            }

            pagina++;

        } while (pagina <= totalPaginas);

        return reportes;
    }

    public void cambiarEstado(
            int reporteId,
            String nuevoEstado,
            String comentario
    ) throws IOException, InterruptedException {

        String token = SesionUsuario.getAccessToken();

        if (token == null || token.isBlank()) {
            throw new IOException("No existe una sesión activa.");
        }

        if (reporteId <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del reporte no es válido."
            );
        }

        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new IllegalArgumentException(
                    "Debes seleccionar un estado."
            );
        }

        JsonObject datos = new JsonObject();
        datos.addProperty("estado", nuevoEstado);
        datos.addProperty(
                "comentario",
                comentario == null ? "" : comentario
        );

        HttpRequest solicitud = HttpRequest.newBuilder()
                .uri(URI.create(
                        baseUrl + "/reportes/" + reporteId + "/estado/"
                ))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .method(
                        "PATCH",
                        HttpRequest.BodyPublishers.ofString(datos.toString())
                )
                .build();

        HttpResponse<String> respuesta = cliente.send(
                solicitud,
                HttpResponse.BodyHandlers.ofString()
        );

        switch (respuesta.statusCode()) {
            case 200 -> {
                return;
            }
            case 400 -> throw new IOException(
                    "El cambio de estado no es válido."
            );
            case 401 -> throw new IOException(
                    "La sesión ha expirado."
            );
            case 403 -> throw new IOException(
                    "No tienes permisos para modificar reportes."
            );
            case 404 -> throw new IOException(
                    "El reporte no existe."
            );
            default -> throw new IOException(
                    "Error HTTP: " + respuesta.statusCode()
            );
        }
    }
}