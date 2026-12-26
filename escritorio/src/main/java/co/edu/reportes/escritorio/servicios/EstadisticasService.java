package co.edu.reportes.escritorio.servicios;

import co.edu.reportes.escritorio.config.ApiConfig;
import co.edu.reportes.escritorio.modelos.Estadisticas;
import co.edu.reportes.escritorio.sesion.SesionUsuario;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

public class EstadisticasService {

    private final HttpClient cliente;
    private final String baseUrl;

    public EstadisticasService() {
        this(
                HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(10))
                        .build(),
                ApiConfig.BASE_URL
        );
    }

    EstadisticasService(HttpClient cliente, String baseUrl) {
        this.cliente = cliente;
        this.baseUrl = baseUrl;
    }

    public Estadisticas obtenerEstadisticas()
            throws IOException, InterruptedException {

        String token = SesionUsuario.getAccessToken();

        if (token == null || token.isBlank()) {
            throw new IOException("No existe una sesión activa.");
        }

        HttpRequest solicitud = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/reportes/estadisticas/"))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> respuesta = cliente.send(
                solicitud,
                HttpResponse.BodyHandlers.ofString()
        );

        switch (respuesta.statusCode()) {
            case 200 -> {
                return interpretarRespuesta(respuesta.body());
            }
            case 401 -> throw new IOException(
                    "La sesión ha expirado."
            );
            case 403 -> throw new IOException(
                    "No tienes permisos para consultar estadísticas."
            );
            default -> throw new IOException(
                    "Error HTTP: " + respuesta.statusCode()
            );
        }
    }

    private Estadisticas interpretarRespuesta(String cuerpo)
            throws IOException {

        try {
            JsonObject json = JsonParser.parseString(cuerpo)
                    .getAsJsonObject();

            int total = json.get("total").getAsInt();

            Map<String, Integer> porEstado = convertirMapa(
                    json.getAsJsonObject("por_estado")
            );

            Map<String, Integer> porCategoria = convertirMapa(
                    json.getAsJsonObject("por_categoria")
            );

            Double promedio = null;

            if (json.has("horas_promedio_resolucion")
                    && !json.get("horas_promedio_resolucion").isJsonNull()) {

                promedio = json.get(
                        "horas_promedio_resolucion"
                ).getAsDouble();
            }

            return new Estadisticas(
                    total,
                    porEstado,
                    porCategoria,
                    promedio
            );

        } catch (RuntimeException e) {
            throw new IOException(
                    "Respuesta JSON de estadísticas inválida.", e
            );
        }
    }

    private Map<String, Integer> convertirMapa(JsonObject objeto) {

        Map<String, Integer> resultado = new LinkedHashMap<>();

        for (var entrada : objeto.entrySet()) {
            resultado.put(
                    entrada.getKey(),
                    entrada.getValue().getAsInt()
            );
        }

        return resultado;
    }
}