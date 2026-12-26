package co.edu.reportes.escritorio.controladores;

import co.edu.reportes.escritorio.App;
import co.edu.reportes.escritorio.modelos.LoginResponse;
import co.edu.reportes.escritorio.servicios.AuthService;
import co.edu.reportes.escritorio.sesion.SesionUsuario;

import java.io.IOException;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginControlador {

    @FXML
    private TextField campoUsuario;

    @FXML
    private PasswordField campoPassword;

    @FXML
    private Label mensajeError;

    private final AuthService authService = new AuthService();

    @FXML
    private void iniciarSesion() {

        String usuario = campoUsuario.getText().trim();
        String password = campoPassword.getText();

        if (usuario.isBlank() || password.isBlank()) {
            mensajeError.setText(
                    "Debes introducir usuario y contraseña."
            );
            return;
        }

        mensajeError.setText("Verificando credenciales...");

        Task<LoginResponse> tarea = new Task<>() {

            @Override
            protected LoginResponse call() throws Exception {
                return authService.login(usuario, password);
            }
        };

        tarea.setOnSucceeded(event -> {

            LoginResponse respuesta = tarea.getValue();

            if (respuesta == null ||
                    respuesta.getUsuario() == null) {

                mensajeError.setText(
                        "Respuesta inválida del servidor."
                );
                return;
            }

            String rol = respuesta.getUsuario().getRol();

            if (!"ADMINISTRADOR".equalsIgnoreCase(rol)) {
                mensajeError.setText(
                        "Acceso denegado. Solo administradores."
                );
                return;
            }

            if (respuesta.getAccess() == null ||
                    respuesta.getAccess().isBlank()) {

                mensajeError.setText(
                        "No se recibió el token de acceso."
                );
                return;
            }

            SesionUsuario.iniciar(
                    respuesta.getAccess(),
                    respuesta.getUsuario().getUsername()
            );

            abrirPanel();
        });

        tarea.setOnFailed(event -> {

            Throwable error = tarea.getException();

            if (error instanceof HttpTimeoutException) {
                mensajeError.setText(
                        "Tiempo de espera agotado. Inténtalo nuevamente."
                );

            } else if (error instanceof ConnectException ||
                    error instanceof UnknownHostException) {

                mensajeError.setText(
                        "No se pudo conectar con el servidor. Comprueba tu conexión."
                );

            } else if (error instanceof IOException) {

                String mensaje = error.getMessage();

                mensajeError.setText(
                        mensaje != null && !mensaje.isBlank()
                                ? mensaje
                                : "No fue posible completar la solicitud."
                );

            } else {
                mensajeError.setText(
                        "Ocurrió un error inesperado al iniciar sesión."
                );
            }
        });

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();
    }

    private void abrirPanel() {

        try {
            FXMLLoader cargador = new FXMLLoader(
                    App.class.getResource("principal.fxml")
            );

            Stage ventana = (Stage)
                    campoUsuario.getScene().getWindow();

            ventana.setScene(
                    new Scene(cargador.load(), 900, 600)
            );

            ventana.setTitle(
                    "Panel de Administración - Reporte de Daños Urbanos"
            );

        } catch (IOException e) {

            SesionUsuario.cerrarSesion();

            mensajeError.setText(
                    "No fue posible abrir el panel administrativo."
            );
        }
    }
}