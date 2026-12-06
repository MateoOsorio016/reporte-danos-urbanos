import pytest

from usuarios.models import CustomUser

URL = "/api/auth/"


@pytest.mark.django_db
class TestRegistro:
    def test_registro_crea_ciudadano(self, cliente):
        respuesta = cliente.post(
            f"{URL}registro/",
            {"username": "nuevo", "email": "nuevo@correo.com", "password": "ClaveSegura123*"},
            format="json",
        )

        assert respuesta.status_code == 201
        assert "password" not in respuesta.data
        assert CustomUser.objects.get(username="nuevo").rol == CustomUser.Rol.CIUDADANO

    def test_registro_no_permite_crear_administradores(self, cliente):
        cliente.post(
            f"{URL}registro/",
            {
                "username": "intruso",
                "email": "intruso@correo.com",
                "password": "ClaveSegura123*",
                "rol": "ADMINISTRADOR",
            },
            format="json",
        )
        assert CustomUser.objects.get(username="intruso").rol == CustomUser.Rol.CIUDADANO

    def test_registro_con_contrasena_debil(self, cliente):
        respuesta = cliente.post(
            f"{URL}registro/",
            {"username": "nuevo", "email": "nuevo@correo.com", "password": "123"},
            format="json",
        )

        assert respuesta.status_code == 400
        assert "password" in respuesta.data

    def test_registro_requiere_correo(self, cliente):
        respuesta = cliente.post(
            f"{URL}registro/",
            {"username": "nuevo", "password": "ClaveSegura123*"},
            format="json",
        )

        assert respuesta.status_code == 400
        assert "email" in respuesta.data

    def test_registro_con_correo_repetido(self, cliente, ciudadano):
        respuesta = cliente.post(
            f"{URL}registro/",
            {"username": "nuevo", "email": "CIUDADANO@correo.com", "password": "ClaveSegura123*"},
            format="json",
        )

        assert respuesta.status_code == 400
        assert "email" in respuesta.data

    def test_registro_guarda_correo_en_minusculas(self, cliente):
        cliente.post(
            f"{URL}registro/",
            {"username": "nuevo", "email": " Nuevo@Correo.com ", "password": "ClaveSegura123*"},
            format="json",
        )
        assert CustomUser.objects.get(username="nuevo").email == "nuevo@correo.com"

    def test_registro_con_usuario_repetido(self, cliente, ciudadano):
        respuesta = cliente.post(
            f"{URL}registro/",
            {"username": "ciudadano", "email": "otro@correo.com", "password": "ClaveSegura123*"},
            format="json",
        )
        assert respuesta.status_code == 400


@pytest.mark.django_db
class TestLogin:
    def test_login_correcto(self, cliente, ciudadano):
        respuesta = cliente.post(
            f"{URL}login/", {"username": "ciudadano", "password": "ClaveSegura123*"}, format="json"
        )

        assert respuesta.status_code == 200
        assert "access" in respuesta.data
        assert "refresh" in respuesta.data
        assert respuesta.data["usuario"]["rol"] == "CIUDADANO"

    def test_login_con_correo(self, cliente, ciudadano):
        respuesta = cliente.post(
            f"{URL}login/",
            {"username": "Ciudadano@Correo.com", "password": "ClaveSegura123*"},
            format="json",
        )

        assert respuesta.status_code == 200
        assert respuesta.data["usuario"]["username"] == "ciudadano"

    def test_login_con_correo_inexistente(self, cliente, ciudadano):
        respuesta = cliente.post(
            f"{URL}login/",
            {"username": "nadie@correo.com", "password": "ClaveSegura123*"},
            format="json",
        )
        assert respuesta.status_code == 401

    def test_login_contrasena_incorrecta(self, cliente, ciudadano):
        respuesta = cliente.post(
            f"{URL}login/", {"username": "ciudadano", "password": "otra"}, format="json"
        )
        assert respuesta.status_code == 401

    def test_login_sin_datos(self, cliente, db):
        assert cliente.post(f"{URL}login/", {}, format="json").status_code == 400

    def test_refresh_token(self, cliente, ciudadano):
        tokens = cliente.post(
            f"{URL}login/", {"username": "ciudadano", "password": "ClaveSegura123*"}, format="json"
        ).data
        respuesta = cliente.post(f"{URL}refresh/", {"refresh": tokens["refresh"]}, format="json")

        assert respuesta.status_code == 200
        assert "access" in respuesta.data

    def test_token_permite_acceder_al_perfil(self, cliente, ciudadano):
        tokens = cliente.post(
            f"{URL}login/", {"username": "ciudadano", "password": "ClaveSegura123*"}, format="json"
        ).data
        cliente.credentials(HTTP_AUTHORIZATION=f"Bearer {tokens['access']}")

        assert cliente.get(f"{URL}perfil/").status_code == 200

    def test_token_invalido(self, cliente, db):
        cliente.credentials(HTTP_AUTHORIZATION="Bearer token-falso")
        assert cliente.get(f"{URL}perfil/").status_code == 401


@pytest.mark.django_db
class TestPerfil:
    def test_perfil(self, cliente, administrador):
        cliente.force_authenticate(administrador)
        respuesta = cliente.get(f"{URL}perfil/")

        assert respuesta.status_code == 200
        assert respuesta.data["username"] == "admin"
        assert respuesta.data["rol"] == "ADMINISTRADOR"

    def test_perfil_requiere_token(self, cliente, db):
        assert cliente.get(f"{URL}perfil/").status_code == 401


@pytest.mark.django_db
class TestCambiarPassword:
    URL_CAMBIO = f"{URL}cambiar-password/"

    def test_cambio_correcto(self, cliente, ciudadano):
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.post(
            self.URL_CAMBIO,
            {"password_actual": "ClaveSegura123*", "password_nueva": "OtraClave456*"},
            format="json",
        )

        assert respuesta.status_code == 200
        ciudadano.refresh_from_db()
        assert ciudadano.check_password("OtraClave456*")

    def test_contrasena_actual_incorrecta(self, cliente, ciudadano):
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.post(
            self.URL_CAMBIO,
            {"password_actual": "equivocada", "password_nueva": "OtraClave456*"},
            format="json",
        )

        assert respuesta.status_code == 400
        assert "password_actual" in respuesta.data

    def test_nueva_igual_a_la_actual(self, cliente, ciudadano):
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.post(
            self.URL_CAMBIO,
            {"password_actual": "ClaveSegura123*", "password_nueva": "ClaveSegura123*"},
            format="json",
        )
        assert respuesta.status_code == 400

    def test_nueva_debil(self, cliente, ciudadano):
        cliente.force_authenticate(ciudadano)
        respuesta = cliente.post(
            self.URL_CAMBIO,
            {"password_actual": "ClaveSegura123*", "password_nueva": "123"},
            format="json",
        )

        assert respuesta.status_code == 400
        assert "password_nueva" in respuesta.data

    def test_requiere_token(self, cliente, db):
        assert cliente.post(self.URL_CAMBIO, {}, format="json").status_code == 401


@pytest.mark.django_db
class TestModeloUsuario:
    def test_correo_vacio_se_guarda_como_nulo(self):
        primero = CustomUser.objects.create_user(username="uno", password="x", email="")
        segundo = CustomUser.objects.create_user(username="dos", password="x")
        assert primero.email is None
        assert segundo.email is None

    def test_correo_se_normaliza(self):
        usuario = CustomUser.objects.create_user(
            username="tres", password="x", email="  Tres@Correo.COM "
        )
        assert usuario.email == "tres@correo.com"


def test_str_del_usuario():
    assert str(CustomUser(username="mateo")) == "mateo"
