package ar.com.padel.desktop.grilla.vista;

import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Pantalla "Próximamente" (DISENO.md §6/§7): resumen del turno elegido en una card y botón para
 * volver a la grilla. Se muestra como diálogo modal; cerrarlo no toca la selección de la matriz
 * (esa selección vive en {@link GrillaVista}, no acá), así se conserva al cerrarse.
 */
public final class DialogoProximamente {

	private DialogoProximamente() {
	}

	public static void mostrar(
			Window propietario, String nombreCancha, LocalDate fecha, String rangoHorario, String precioFormateado) {
		Stage dialogo = new Stage();
		if (propietario != null) {
			dialogo.initOwner(propietario);
			dialogo.initModality(Modality.WINDOW_MODAL);
		}
		dialogo.setTitle("Próximamente");

		Label titulo = new Label("Próximamente");
		titulo.getStyleClass().add("titulo-complejo");

		Label resumenCancha = new Label(nombreCancha);
		Label resumenFecha = new Label(fecha.toString());
		resumenFecha.getStyleClass().add("texto-secundario");
		Label resumenHorario = new Label(rangoHorario);
		Label resumenPrecio = new Label(precioFormateado);

		VBox card = new VBox(6, resumenCancha, resumenFecha, resumenHorario, resumenPrecio);
		card.getStyleClass().add("card-proximamente");
		card.setPadding(new Insets(16));

		Button botonVolver = new Button("Volver a la grilla");
		botonVolver.getStyleClass().add("boton-secundario");
		botonVolver.setOnAction(evento -> dialogo.close());

		VBox raiz = new VBox(16, titulo, card, botonVolver);
		raiz.setPadding(new Insets(24));
		raiz.getStyleClass().add("root");

		Scene escena = new Scene(raiz, 360, 280);
		if (propietario != null && propietario.getScene() != null) {
			escena.getStylesheets().addAll(propietario.getScene().getStylesheets());
		}
		dialogo.setScene(escena);
		dialogo.showAndWait();
	}
}
