package co.edu.reportes.escritorio.controladores;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import co.edu.reportes.escritorio.modelos.Reporte;
import co.edu.reportes.escritorio.servicios.ReporteService;

import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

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

    private final ReporteService reporteService = new ReporteService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        colId.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        colCiudadano.setCellValueFactory(
                new PropertyValueFactory<>("ciudadano"));

        colCategoria.setCellValueFactory(
                new PropertyValueFactory<>("categoriaNombre"));

        colEstado.setCellValueFactory(
                new PropertyValueFactory<>("estado"));

        colPrioridad.setCellValueFactory(
                new PropertyValueFactory<>("prioridad"));

        cargarDatos();
    }

    private void cargarDatos() {

        tablaReportes.setPlaceholder(
                new javafx.scene.control.Label(
                        "Cargando reportes..."
                )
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
                        new javafx.scene.control.Label(
                                "No hay reportes disponibles."
                        )
                );
            }
        });

        tarea.setOnFailed(event -> {

            Throwable error = tarea.getException();

            String mensaje = error != null
                    && error.getMessage() != null
                    ? error.getMessage()
                    : "No fue posible cargar los reportes.";

            tablaReportes.setPlaceholder(
                    new javafx.scene.control.Label(mensaje)
            );
        });

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();
    }
}