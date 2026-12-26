package co.edu.reportes.escritorio.sesion;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class SesionUsuarioTest {

    @AfterEach
    void limpiarSesion() {
        SesionUsuario.cerrarSesion();
    }

    @Test
    void iniciaSesionCorrectamente() {

        SesionUsuario.iniciar("token-prueba", "alex");

        assertEquals(
                "token-prueba",
                SesionUsuario.getAccessToken()
        );

        assertEquals(
                "alex",
                SesionUsuario.getUsername()
        );

        assertTrue(SesionUsuario.estaAutenticado());
    }

    @Test
    void cierraSesionCorrectamente() {

        SesionUsuario.iniciar("token-prueba", "alex");

        SesionUsuario.cerrarSesion();

        assertNull(SesionUsuario.getAccessToken());
        assertNull(SesionUsuario.getUsername());
        assertFalse(SesionUsuario.estaAutenticado());
    }

    @Test
    void rechazaTokenVacio() {

        SesionUsuario.iniciar("", "alex");

        assertFalse(SesionUsuario.estaAutenticado());
    }

    @Test
    void rechazaTokenNulo() {

        SesionUsuario.iniciar(null, "alex");

        assertFalse(SesionUsuario.estaAutenticado());
    }
}