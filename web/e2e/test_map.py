"""Pruebas E2E de la interfaz web con Selenium y respuestas API simuladas."""

import json
import os
from pathlib import Path

import pytest
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import Select, WebDriverWait

BASE_URL = os.getenv("WEB_URL", "http://localhost:4173")

CATEGORIAS = [
    {"id": 1, "nombre": "Hueco en la vía", "descripcion": ""},
    {"id": 2, "nombre": "Alumbrado público", "descripcion": ""},
    {"id": 3, "nombre": "Basura", "descripcion": ""},
]

REPORTES = [
    {
        "id": 1, "categoria": 1, "categoria_nombre": "Hueco en la vía",
        "estado": "PENDIENTE", "descripcion": "Hueco grande en el carril derecho",
        "direccion": "Dirección de ejemplo 1", "latitud": 4.6486,
        "longitud": -74.0628, "foto": None,
        "fecha_creacion": "2026-12-01T10:00:00-05:00",
    },
    {
        "id": 2, "categoria": 2, "categoria_nombre": "Alumbrado público",
        "estado": "EN_REVISION", "descripcion": "Poste sin luz hace una semana",
        "direccion": "Dirección de ejemplo 2", "latitud": 4.6533,
        "longitud": -74.0836, "foto": None,
        "fecha_creacion": "2026-12-01T10:00:00-05:00",
    },
    {
        "id": 3, "categoria": 3, "categoria_nombre": "Basura",
        "estado": "EN_PROCESO", "descripcion": "Acumulación de basura en la esquina",
        "direccion": "Dirección de ejemplo 3", "latitud": 4.6097,
        "longitud": -74.0817, "foto": None,
        "fecha_creacion": "2026-12-01T10:00:00-05:00",
    },
    {
        "id": 4, "categoria": 1, "categoria_nombre": "Hueco en la vía",
        "estado": "RESUELTO", "descripcion": "Hueco reparado frente al parque",
        "direccion": "Dirección de ejemplo 4", "latitud": 4.6682,
        "longitud": -74.0539, "foto": None,
        "fecha_creacion": "2026-12-01T10:00:00-05:00",
    },
]


@pytest.fixture
def driver():
    options = webdriver.ChromeOptions()
    options.add_argument("--headless=new")
    options.add_argument("--no-sandbox")
    options.add_argument("--disable-gpu")
    options.add_argument("--window-size=1280,800")

    browser = webdriver.Chrome(options=options)

    # Intercepta fetch antes de cargar React. No modifica la aplicación
    # ni realiza solicitudes de autenticación contra el backend real.
    mock_data = json.dumps({
        "categorias": CATEGORIAS,
        "reportes": REPORTES,
    })

    script = """
    (() => {
      const data = __MOCK_DATA__;
      const originalFetch = window.fetch.bind(window);

      const response = (body, status = 200) =>
        Promise.resolve(new Response(JSON.stringify(body), {
          status,
          headers: { "Content-Type": "application/json" }
        }));

      window.fetch = (input, init = {}) => {
        const requestUrl = typeof input === "string" ? input : input.url;
        const path = new URL(requestUrl, window.location.href).pathname;

        if (path.endsWith("/auth/login/")) {
          return response({
            access: "e2e-access-token",
            refresh: "e2e-refresh-token",
            usuario: {
              id: 999,
              username: "selenium-test",
              email: "selenium@example.test",
              rol: "CIUDADANO"
            }
          });
        }

        if (path.endsWith("/auth/refresh/")) {
          return response({ access: "e2e-access-token" });
        }

        if (path.endsWith("/categorias/")) {
          return response(data.categorias);
        }

        if (path.endsWith("/reportes/")) {
          return response({
            results: data.reportes,
            total_paginas: 1,
            pagina: 1
          });
        }

        const detailMatch = path.match(/\\/reportes\\/(\\d+)\\/$/);
        if (detailMatch) {
          const report = data.reportes.find(
            item => item.id === Number(detailMatch[1])
          );

          if (report) {
            return response({ ...report, seguimientos: [] });
          }

          return response({ detail: "No encontrado" }, 404);
        }

        return originalFetch(input, init);
      };
    })();
    """.replace("__MOCK_DATA__", mock_data)

    browser.execute_cdp_cmd(
        "Page.addScriptToEvaluateOnNewDocument",
        {"source": script},
    )

    try:
        browser.get(BASE_URL)
        wait = WebDriverWait(browser, 15)

        wait.until(
            EC.visibility_of_element_located(
                (By.CSS_SELECTOR, '[data-testid="login-username"]')
            )
        )

        browser.find_element(
            By.CSS_SELECTOR, '[data-testid="login-username"]'
        ).send_keys("selenium-test")

        browser.find_element(
            By.CSS_SELECTOR, '[data-testid="login-password"]'
        ).send_keys("e2e-password")

        browser.find_element(
            By.CSS_SELECTOR, '[data-testid="login-submit"]'
        ).click()

        wait.until(
            EC.visibility_of_element_located(
                (By.CSS_SELECTOR, '[data-testid="count"]')
            )
        )

        wait.until(lambda d: len(pins(d)) == 4)

        yield browser

    finally:
        browser.quit()


def by_id(driver, test_id):
    return driver.find_element(
        By.CSS_SELECTOR, f'[data-testid="{test_id}"]'
    )


def pins(driver):
    return driver.find_elements(
        By.CSS_SELECTOR, ".leaflet-marker-icon"
    )


def capture_evidence(driver, filename):
    evidence_dir = (
        Path(__file__).resolve().parents[2]
        / "docs" / "pruebas" / "web" / "evidencias"
    )
    evidence_dir.mkdir(parents=True, exist_ok=True)

    filepath = evidence_dir / filename
    if not driver.save_screenshot(str(filepath)):
        raise RuntimeError(f"No se pudo guardar la evidencia: {filepath}")

    print(f"\nEvidencia guardada: {filepath}")


def test_shows_one_pin_per_report(driver):
    assert len(pins(driver)) == 4
    assert by_id(driver, "count").text == "Reportes: 4"
    capture_evidence(driver, "CP-WEB-01-marcadores.png")


@pytest.mark.parametrize(
    "test_id, value, expected",
    [
        ("filter-category", "1", 2),
        ("filter-status", "RESUELTO", 1),
    ],
)
def test_filters_update_pins(driver, test_id, value, expected):
    Select(by_id(driver, test_id)).select_by_value(value)

    WebDriverWait(driver, 10).until(
        lambda d: len(pins(d)) == expected
    )

    assert by_id(driver, "count").text == f"Reportes: {expected}"
    filename = (
        "CP-WEB-02-filtro-categoria.png"
        if test_id == "filter-category"
        else "CP-WEB-03-filtro-estado.png"
    )
    capture_evidence(driver, filename)


def test_clicking_pin_opens_detail(driver):
    marker = WebDriverWait(driver, 10).until(
        EC.element_to_be_clickable((
            By.CSS_SELECTOR,
            '.leaflet-marker-icon[title="Basura #3"]',
        ))
    )
    marker.click()

    detail = WebDriverWait(driver, 10).until(
        EC.visibility_of_element_located(
            (By.CSS_SELECTOR, '[data-testid="report-detail"]')
        )
    )

    assert "En proceso" in detail.text
    assert "Dirección de ejemplo 3" in detail.text
    assert "Acumulación de basura en la esquina" in detail.text
    capture_evidence(driver, "CP-WEB-04-detalle-reporte.png")
