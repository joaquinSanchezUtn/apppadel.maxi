package ar.com.padel.desktop;

import ar.com.padel.desktop.grilla.vista.GrillaVista;
import java.util.prefs.Preferences;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Launcher del cliente de escritorio: título, toggle de tema y un acceso directo a la grilla de
 * World Padel Center (Paso 1, pantalla 2). El login (Paso 2) todavía no existe, así que no hay
 * selector de complejos: alcanza con probar la grilla contra el complejo sembrado en dev.
 */
public class App extends Application {

	private static final String API_BASE_URL = "http://localhost:8080";
	private static final String SLUG_DEMO = "world-padel-center";
	private static final String PREF_TEMA = "tema";
	private static final Preferences PREFS = Preferences.userNodeForPackage(App.class);

	private Stage escenario;
	private Scene escena;

	@Override
	public void start(Stage escenario) {
		this.escenario = escenario;
		escenario.setTitle("AppPadel");
		mostrarLauncher();
		escenario.show();
	}

	private void mostrarLauncher() {
		Label titulo = new Label("AppPadel");
		titulo.getStyleClass().add("titulo-complejo");

		Button botonTema = new Button();
		botonTema.getStyleClass().add("boton-secundario");
		botonTema.setOnAction(e -> alternarTema(botonTema));

		Button botonGrilla = new Button("Ver grilla — World Padel Center");
		botonGrilla.getStyleClass().add("boton-primario");
		botonGrilla.setOnAction(e -> mostrarGrilla(SLUG_DEMO));

		HBox cabecera = new HBox(12, titulo, botonTema);
		VBox raiz = new VBox(24, cabecera, botonGrilla);
		raiz.getStyleClass().add("root");
		raiz.setPadding(new Insets(24));

		escena = new Scene(raiz, 720, 480);
		escenario.setScene(escena);
		aplicarHojas(leerTema());
		actualizarTextoBotonTema(botonTema);
	}

	private void mostrarGrilla(String slug) {
		GrillaVista vista = new GrillaVista(slug, API_BASE_URL, this::mostrarLauncher, this::alternarTemaDesdeGrilla);
		escena = new Scene(vista, 1024, 720);
		escenario.setScene(escena);
		aplicarHojas(leerTema());
	}

	private void alternarTemaDesdeGrilla() {
		guardarTema("dark".equals(leerTema()) ? "light" : "dark");
		aplicarHojas(leerTema());
	}

	private void alternarTema(Button boton) {
		guardarTema("dark".equals(leerTema()) ? "light" : "dark");
		aplicarHojas(leerTema());
		actualizarTextoBotonTema(boton);
	}

	private void actualizarTextoBotonTema(Button boton) {
		boton.setText("Tema: " + ("dark".equals(leerTema()) ? "oscuro" : "claro"));
	}

	private void aplicarHojas(String tema) {
		escena.getStylesheets().clear();
		String hojaTokens = "dark".equals(tema) ? "/tokens-dark.css" : "/tokens-light.css";
		escena.getStylesheets().add(getClass().getResource(hojaTokens).toExternalForm());
		escena.getStylesheets().add(getClass().getResource("/componentes.css").toExternalForm());
	}

	private String leerTema() {
		return PREFS.get(PREF_TEMA, "dark");
	}

	private void guardarTema(String tema) {
		PREFS.put(PREF_TEMA, tema);
	}

	public static void main(String[] args) {
		launch(args);
	}
}
