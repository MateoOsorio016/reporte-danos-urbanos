package co.edu.reportes.escritorio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage ventana) throws Exception {
        FXMLLoader cargador = new FXMLLoader(App.class.getResource("principal.fxml"));
        ventana.setTitle("Panel de Administración - Reporte de Daños Urbanos");
        ventana.setScene(new Scene(cargador.load(), 900, 600));
        ventana.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
