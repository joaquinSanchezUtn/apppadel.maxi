package ar.com.padel.desktop;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Pantalla "hola" del paso 0: título fijo y respuesta cruda de GET /health.
 * Usa HttpClient directo (el cliente OpenAPI generado es para el resto de la API).
 */
public class App extends Application {

    private static final String HEALTH_URL = "http://localhost:8080/health";

    @Override
    public void start(Stage escenario) {
        Label titulo = new Label("Hola apppadel");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label respuesta = new Label("Consultando /health...");
        respuesta.setWrapText(true);

        VBox raiz = new VBox(12, titulo, respuesta);
        raiz.setPadding(new Insets(24));

        escenario.setTitle("AppPadel");
        escenario.setScene(new Scene(raiz, 640, 220));
        escenario.show();

        Thread.ofVirtual().start(() -> {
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
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
