"""Pruebas de UI con Selenium sobre los datos de ejemplo (VITE_API_URL vacío).

Uso: npm run build && npm run preview   (otra terminal)   pytest e2e
"""
import os

import pytest
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import Select, WebDriverWait

BASE_URL = os.getenv("WEB_URL", "http://localhost:4173")


@pytest.fixture
def driver():
    options = webdriver.ChromeOptions()
    for argument in ("--headless=new", "--no-sandbox", "--window-size=1280,800"):
        options.add_argument(argument)
    if os.getenv("CHROME_BIN"):
        options.binary_location = os.environ["CHROME_BIN"]
    service = webdriver.ChromeService(executable_path=os.getenv("CHROMEDRIVER"))
    browser = webdriver.Chrome(options=options, service=service)
    browser.get(BASE_URL)
    WebDriverWait(browser, 10).until(lambda d: d.find_elements(By.CSS_SELECTOR, "[data-testid=count]"))
    yield browser
    browser.quit()


def by_id(driver, test_id):
    return driver.find_element(By.CSS_SELECTOR, f"[data-testid={test_id}]")


def pins(driver):
    return driver.find_elements(By.CSS_SELECTOR, ".leaflet-marker-icon")


def test_shows_one_pin_per_report(driver):
    assert len(pins(driver)) == 4


@pytest.mark.parametrize(
    "test_id,value,expected",
    [("filter-category", "pothole", 2), ("filter-status", "resolved", 1)],
)
def test_filters_update_pins(driver, test_id, value, expected):
    Select(by_id(driver, test_id)).select_by_value(value)
    assert len(pins(driver)) == expected
    assert by_id(driver, "count").text == f"Reportes: {expected}"


def test_clicking_pin_opens_detail(driver):
    driver.find_element(By.CSS_SELECTOR, ".leaflet-marker-icon[title='Basura #3']").click()
    detail = by_id(driver, "report-detail").text
    assert "En proceso" in detail
    assert "Dirección de ejemplo 3" in detail
