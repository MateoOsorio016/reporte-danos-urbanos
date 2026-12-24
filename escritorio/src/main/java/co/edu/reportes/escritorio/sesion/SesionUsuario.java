package co.edu.reportes.escritorio.sesion;

public final class SesionUsuario {

    private static String accessToken;
    private static String username;

    private SesionUsuario() {
    }

    public static void iniciar(String token, String usuario) {
        accessToken = token;
        username = usuario;
    }

    public static String getAccessToken() {
        return accessToken;
    }

    public static String getUsername() {
        return username;
    }

    public static boolean estaAutenticado() {
        return accessToken != null && !accessToken.isBlank();
    }

    public static void cerrarSesion() {
        accessToken = null;
        username = null;
    }
}