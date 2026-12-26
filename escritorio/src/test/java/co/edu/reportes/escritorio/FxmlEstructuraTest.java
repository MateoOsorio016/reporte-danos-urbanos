package co.edu.reportes.escritorio;

import static org.junit.jupiter.api.Assertions.*;

import java.io.InputStream;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;

class FxmlEstructuraTest {

    @Test
    void archivosFxmlSonValidos() throws Exception {

        String[] archivos = {
                "login.fxml",
                "principal.fxml",
                "estadisticas.fxml"
        };

        for (String archivo : archivos) {

            String ruta = "/co/edu/reportes/escritorio/" + archivo;

            try (InputStream entrada =
                    getClass().getResourceAsStream(ruta)) {

                assertNotNull(
                        entrada,
                        "No se encontró el archivo: " + archivo
                );

                DocumentBuilderFactory fabrica =
                        DocumentBuilderFactory.newInstance();

                fabrica.setFeature(
                        "http://apache.org/xml/features/disallow-doctype-decl",
                        true
                );

                fabrica.setFeature(
                        XMLConstants.FEATURE_SECURE_PROCESSING,
                        true
                );

                fabrica.setXIncludeAware(false);
                fabrica.setExpandEntityReferences(false);

                assertNotNull(
                        fabrica.newDocumentBuilder().parse(entrada),
                        "XML inválido: " + archivo
                );
            }
        }
    }
}