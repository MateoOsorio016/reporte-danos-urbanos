package co.edu.reportes.escritorio.controladores;

import co.edu.reportes.escritorio.modelos.Estadisticas;
import co.edu.reportes.escritorio.servicios.EstadisticasService;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class EstadisticasControlador {

    @FXML
    private Label lblTotal;

    @FXML
    private Label lblPromedio;

    @FXML
    private Label lblMensaje;

    @FXML
    private ListView<String> listaEstados;

    @FXML
    private ListView<String> listaCategorias;

    @FXML
    private Button btnActualizar;

    private static final Map<String, String> NOMBRES_ESTADOS = Map.of(
            "PENDIENTE", "Pendiente",
            "EN_REVISION", "En revisión",
            "EN_PROCESO", "En proceso",
            "RESUELTO", "Resuelto",
            "RECHAZADO", "Rechazado"
    );

    private final EstadisticasService servicio =
            new EstadisticasService();

    @FXML
    private void initialize() {
        actualizarEstadisticas();
    }

    @FXML
    private void actualizarEstadisticas() {

        btnActualizar.setDisable(true);
        lblMensaje.setText("Consultando estadísticas...");

        Task<Estadisticas> tarea = new Task<>() {

            @Override
            protected Estadisticas call() throws Exception {
                return servicio.obtenerEstadisticas();
            }
        };

        tarea.setOnSucceeded(event -> {

            Estadisticas datos = tarea.getValue();

            lblTotal.setText(
                    String.valueOf(datos.total())
            );

            listaEstados.getItems().setAll(
                    convertirListado(datos.porEstado())
            );

            listaCategorias.getItems().setAll(
                    convertirListado(datos.porCategoria())
            );

            Double promedio = datos.horasPromedioResolucion();

            lblPromedio.setText(
                    promedio == null
                            ? "Sin datos"
                            : String.format("%.2f horas", promedio)
            );

            lblMensaje.setText("Estadísticas actualizadas.");

            btnActualizar.setDisable(false);
        });

        tarea.setOnFailed(event -> {

            Throwable error = tarea.getException();

            lblMensaje.setText(
                    error != null
                            && error.getMessage() != null
                            && !error.getMessage().isBlank()
                            ? error.getMessage()
                            : "No fue posible cargar las estadísticas."
            );

            btnActualizar.setDisable(false);
        });

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();
    }

    private List<String> convertirListado(
            Map<String, Integer> datos
    ) {

        return datos.entrySet()
                .stream()
                .map(entrada ->
                        NOMBRES_ESTADOS.getOrDefault(
                                entrada.getKey(),
                                entrada.getKey()
                        )
                                + ": "
                                + entrada.getValue()
                )
                .toList();
    }

    @FXML
    private void volverAlPanel() {

        try {

            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource(
                            "/co/edu/reportes/escritorio/principal.fxml"
                    )
            );

            Parent raiz = cargador.load();

            Stage ventana = (Stage) lblTotal
                    .getScene()
                    .getWindow();

            ventana.setScene(new Scene(raiz));

        } catch (IOException e) {

            lblMensaje.setText(
                    "No fue posible regresar al panel."
            );
        }
    }
}