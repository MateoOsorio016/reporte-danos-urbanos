package co.edu.reportes.escritorio.controladores;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import co.edu.reportes.escritorio.modelos.Reporte;
import co.edu.reportes.escritorio.servicios.ReporteService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class PrincipalControlador implements Initializable {

    @FXML
    private TableView<Reporte> tablaReportes;

    @FXML
    private TableColumn<Reporte, Integer> colId;

    @FXML
    private TableColumn<Reporte, String> colCiudadano;

    @FXML
    private TableColumn<Reporte, String> colCategoria;

    @FXML
    private TableColumn<Reporte, String> colEstado;

    @FXML
    private TableColumn<Reporte, String> colPrioridad;

    @FXML
    private ComboBox<String> comboEstado;

    @FXML
    private TextArea txtComentario;

    @FXML
    private Button btnActualizarEstado;

    @FXML
    private Label lblMensaje;

    private final ReporteService reporteService = new ReporteService();

    private boolean actualizando = false;

    private static final Map<String, List<String>> TRANSICIONES = Map.of(
            "PENDIENTE", List.of("EN_REVISION", "RECHAZADO"),
            "EN_REVISION", List.of("EN_PROCESO", "RECHAZADO"),
            "EN_PROCESO", List.of("RESUELTO"),
            "RESUELTO", List.of(),
            "RECHAZADO", List.of()
    );

    private static final Map<String, String> NOMBRES_ESTADOS = Map.of(
            "PENDIENTE", "Pendiente",
            "EN_REVISION", "En revisión",
            "EN_PROCESO", "En proceso",
            "RESUELTO", "Resuelto",
            "RECHAZADO", "Rechazado"
    );

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        colId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        colCiudadano.setCellValueFactory(
                new PropertyValueFactory<>("ciudadano")
        );

        colCategoria.setCellValueFactory(
                new PropertyValueFactory<>("categoriaNombre")
        );

        colEstado.setCellValueFactory(celda ->
                new SimpleStringProperty(
                        NOMBRES_ESTADOS.getOrDefault(
                                celda.getValue().getEstado(),
                                celda.getValue().getEstado()
                        )
                )
        );

        colPrioridad.setCellValueFactory(celda ->
                new SimpleStringProperty(
                        legible(celda.getValue().getPrioridad())
                )
        );

        configurarSelectorEstados();

        btnActualizarEstado.setDisable(true);

        tablaReportes.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {
                    if (!actualizando) {
                        actualizarEstadosDisponibles(seleccionado);
                    }
                });

        comboEstado.valueProperty().addListener(
                (observable, anterior, nuevo) ->
                        actualizarBoton()
        );

        cargarDatos(null);
    }

    private void configurarSelectorEstados() {

        comboEstado.setConverter(new StringConverter<>() {

            @Override
            public String toString(String estado) {

                if (estado == null) {
                    return "";
                }

                return NOMBRES_ESTADOS.getOrDefault(
                        estado,
                        estado
                );
            }

            @Override
            public String fromString(String texto) {

                return NOMBRES_ESTADOS.entrySet()
                        .stream()
                        .filter(entrada ->
                                entrada.getValue().equals(texto)
                        )
                        .map(Map.Entry::getKey)
                        .findFirst()
                        .orElse(texto);
            }
        });
    }

    private void actualizarEstadosDisponibles(Reporte reporte) {

        comboEstado.getItems().clear();
        comboEstado.setValue(null);
        txtComentario.clear();

        if (reporte == null) {
            lblMensaje.setText("Selecciona un reporte.");
            actualizarBoton();
            return;
        }

        List<String> estados = TRANSICIONES.getOrDefault(
                reporte.getEstado(),
                List.of()
        );

        comboEstado.setItems(
                FXCollections.observableArrayList(estados)
        );

        comboEstado.setPromptText(
                estados.isEmpty()
                        ? "Estado final"
                        : "Seleccione un estado"
        );

        if (estados.isEmpty()) {

            lblMensaje.setText(
                    "El reporte #" + reporte.getId()
                            + " no permite más cambios de estado."
            );

        } else {

            lblMensaje.setText(
                    "Reporte #" + reporte.getId()
                            + " - Estado actual: "
                            + NOMBRES_ESTADOS.getOrDefault(
                                    reporte.getEstado(),
                                    reporte.getEstado()
                            )
            );
        }

        actualizarBoton();
    }

    private void actualizarBoton() {

        boolean sinOpciones = actualizando
                || comboEstado.getItems().isEmpty();

        comboEstado.setDisable(sinOpciones);
        txtComentario.setDisable(sinOpciones);

        btnActualizarEstado.setDisable(
                actualizando
                        || tablaReportes.getSelectionModel()
                                .getSelectedItem() == null
                        || comboEstado.getValue() == null
        );
    }

    private void cargarDatos(String mensajeExito) {

        tablaReportes.setPlaceholder(
                new Label("Cargando reportes...")
        );

        Task<List<Reporte>> tarea = new Task<>() {

            @Override
            protected List<Reporte> call() throws Exception {
                return reporteService.obtenerReportes();
            }
        };

        tarea.setOnSucceeded(event -> {

            List<Reporte> reportes = tarea.getValue();

            tablaReportes.setItems(
                    FXCollections.observableArrayList(reportes)
            );

            if (reportes.isEmpty()) {
                tablaReportes.setPlaceholder(
                        new Label("No hay reportes disponibles.")
                );
            }

            actualizarEstadosDisponibles(null);

            if (mensajeExito != null) {
                lblMensaje.setText(mensajeExito);
            }

            actualizando = false;
            tablaReportes.setDisable(false);

            actualizarBoton();
        });

        tarea.setOnFailed(event -> {

            String mensaje = obtenerMensajeError(
                    tarea.getException(),
                    "No fue posible cargar los reportes."
            );

            tablaReportes.setPlaceholder(
                    new Label(mensaje)
            );

            lblMensaje.setText(
                    mensajeExito == null
                            ? mensaje
                            : mensajeExito
                                    + " No se pudo recargar la tabla: "
                                    + mensaje
            );

            actualizando = false;
            tablaReportes.setDisable(false);

            actualizarBoton();
        });

        ejecutarTarea(tarea);
    }

    @FXML
    private void actualizarEstado() {

        if (actualizando) {
            return;
        }

        Reporte seleccionado = tablaReportes
                .getSelectionModel()
                .getSelectedItem();

        String nuevoEstado = comboEstado.getValue();

        if (seleccionado == null || nuevoEstado == null) {

            lblMensaje.setText(
                    "Selecciona un reporte y un nuevo estado."
            );

            return;
        }

        List<String> permitidos = TRANSICIONES.getOrDefault(
                seleccionado.getEstado(),
                List.of()
        );

        if (!permitidos.contains(nuevoEstado)) {

            lblMensaje.setText(
                    "La transición seleccionada no está permitida."
            );

            return;
        }

        String comentario = txtComentario.getText().trim();

        if (comentario.length() > 300) {

            lblMensaje.setText(
                    "El comentario no puede superar 300 caracteres."
            );

            return;
        }

        int reporteId = seleccionado.getId();

        actualizando = true;

        btnActualizarEstado.setDisable(true);
        tablaReportes.setDisable(true);
        comboEstado.setDisable(true);
        txtComentario.setDisable(true);

        lblMensaje.setText("Actualizando estado...");

        Task<Void> tarea = new Task<>() {

            @Override
            protected Void call() throws Exception {

                reporteService.cambiarEstado(
                        reporteId,
                        nuevoEstado,
                        comentario
                );

                return null;
            }
        };

        tarea.setOnSucceeded(event -> {

            String nombreEstado = NOMBRES_ESTADOS.getOrDefault(
                    nuevoEstado,
                    nuevoEstado
            );

            cargarDatos(
                    "Reporte #" + reporteId
                            + " actualizado correctamente a "
                            + nombreEstado + "."
            );
        });

        tarea.setOnFailed(event -> {

            actualizando = false;

            tablaReportes.setDisable(false);

            actualizarBoton();

            lblMensaje.setText(
                    obtenerMensajeError(
                            tarea.getException(),
                            "No fue posible actualizar el estado."
                    )
            );
        });

        ejecutarTarea(tarea);
    }

    // NAVEGACIÓN HACIA ESTADÍSTICAS

    @FXML
    private void abrirEstadisticas() {

        try {

            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource(
                            "/co/edu/reportes/escritorio/estadisticas.fxml"
                    )
            );

            Parent raiz = cargador.load();

            Stage ventana = (Stage) tablaReportes
                    .getScene()
                    .getWindow();

            ventana.setScene(new Scene(raiz));

        } catch (IOException e) {

            lblMensaje.setText(
                    "No fue posible abrir las estadísticas."
            );
        }
    }

    private String obtenerMensajeError(
            Throwable error,
            String mensajePredeterminado
    ) {

        if (error != null
                && error.getMessage() != null
                && !error.getMessage().isBlank()) {

            return error.getMessage();
        }

        return mensajePredeterminado;
    }

    private String legible(String texto) {

        if (texto == null || texto.isBlank()) {
            return "";
        }

        String limpio = texto.replace("_", " ").toLowerCase();

        return Character.toUpperCase(limpio.charAt(0))
                + limpio.substring(1);
    }

    private void ejecutarTarea(Task<?> tarea) {

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();
    }
}