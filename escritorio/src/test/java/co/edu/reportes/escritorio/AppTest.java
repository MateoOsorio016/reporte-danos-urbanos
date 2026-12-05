package co.edu.reportes.escritorio;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class AppTest {
    @Test
    void laVistaPrincipalExiste() {
        assertNotNull(App.class.getResource("principal.fxml"));
    }
}
