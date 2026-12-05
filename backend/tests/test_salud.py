def test_login_existe(client):
    """Prueba mínima para que el pipeline tenga algo que correr."""
    respuesta = client.post("/api/auth/login/", {})
    assert respuesta.status_code == 400
