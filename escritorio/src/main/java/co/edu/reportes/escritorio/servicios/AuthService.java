package co.edu.reportes.escritorio.servicios;

import co.edu.reportes.escritorio.config.ApiConfig;

public class AuthService {

    public void probarConexion() {

        System.out.println(
                "URL API: "
                + ApiConfig.BASE_URL
                + "/auth/login/");
    }
}