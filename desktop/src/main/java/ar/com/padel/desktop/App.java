package ar.com.padel.desktop;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.prefs.Preferences;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Pantalla "hola" del paso 0: título, toggle de tema y respuesta de GET /health.
 */
public class App extends Application {

    private static final String HEALTH_URL = "http://localhost:8080/health";
    private static final String PREF_TEMA = "tema";
    private static final Preferences PREFS = Preferences.userNodeForPackage(App.class);

    private Scene escena;
    private VBox raiz;

    @Override
    public void start(Stage escenario) {
        Label titulo = new Label("Hola apppadel");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Button botonTema = new Button();
        botonTema.setOnAction(e -> alternarTema(escenario, botonTema));

        Label respuesta = new Label("Consultando /health...");
        respuesta.setWrapText(true);

        HBox cabecera = new HBox(12, titulo, botonTema);
        raiz = new VBox(12, cabecera, respuesta);
        raiz.setPadding(new Insets(24));

        escena = new Scene(raiz, 640, 260);
        escenario.setTitle("AppPadel");
        escenario.setScene(escena);
        aplicarTema(escenario, botonTema, leerTema());
        escenario.show();

        Thread.ofVirtual().start(() -> consultarHealth(respuesta));
    }

    private static void consultarHealth(Label respuesta) {
        try {
            HttpClient cliente = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(HEALTH_URL))
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();
            HttpResponse<String> httpRespuesta =
                    cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
            String texto = httpRespuesta.statusCode() + " — " + httpRespuesta.body();
            Platform.runLater(() -> respuesta.setText(texto));
        } catch (Exception excepcion) {
            Platform.runLater(() -> respuesta.setText("Error: " + excepcion.getMessage()));
        }
    }

    private String leerTema() {
        return PREFS.get(PREF_TEMA, "dark");
    }

    private void guardarTema(String tema) {
        PREFS.put(PREF_TEMA, tema);
    }

    private void alternarTema(Stage escenario, Button boton) {
        String siguiente = "dark".equals(leerTema()) ? "light" : "dark";
        aplicarTema(escenario, boton, siguiente);
    }

    private void aplicarTema(Stage escenario, Button boton, String tema) {
        guardarTema(tema);
        escena.getStylesheets().clear();
        String hoja = "dark".equals(tema) ? "/tokens-dark.css" : "/tokens-light.css";
        escena.getStylesheets().add(getClass().getResource(hoja).toExternalForm());
        raiz.setStyle("-fx-background-color: -color-fondo;");
        boton.setText("Tema: " + ("dark".equals(tema) ? "oscuro" : "claro"));
        escenario.setTitle("AppPadel");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
