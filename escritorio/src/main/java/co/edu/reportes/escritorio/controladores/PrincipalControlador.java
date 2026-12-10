package co.edu.reportes.escritorio.controladores;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import co.edu.reportes.escritorio.modelos.Reporte;

public class PrincipalControlador {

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
    public void initialize() {

    }
}