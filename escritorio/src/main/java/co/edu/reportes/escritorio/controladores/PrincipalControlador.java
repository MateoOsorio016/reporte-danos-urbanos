package co.edu.reportes.escritorio.controladores;

import java.util.List;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import co.edu.reportes.escritorio.modelos.Reporte;
import co.edu.reportes.escritorio.servicios.ReporteService;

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

        ReporteService servicio = new ReporteService();

        List<Reporte> reportes = servicio.obtenerReportes();

        System.out.println("Reportes encontrados: " + reportes.size());

        ObservableList<Reporte> datos =
                FXCollections.observableArrayList(reportes);

        tablaReportes.setItems(datos);
    }
}