package co.edu.reportes.escritorio.modelos;

public class LoginResponse {

    private String access;
    private String refresh;
    private Usuario usuario;

    public String getAccess() {
        return access;
    }

    public String getRefresh() {
        return refresh;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public static class Usuario {

        private int id;
        private String username;
        private String email;
        private String rol;

        public int getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getEmail() {
            return email;
        }

        public String getRol() {
            return rol;
        }
    }
}