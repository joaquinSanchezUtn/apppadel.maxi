package ar.com.padel.desktop.grilla.vista;

import ar.com.padel.desktop.grilla.DiaTira;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * TiraDias del escritorio: mismo componente y mismos estados que la tira web (DISENO.md §6),
 * alimentada por {@code DerivadosGrilla.dias}. Un chip por día, "Hoy" primero.
 */
public class TiraDiasVista extends HBox {

	private final Consumer<DiaTira> alSeleccionar;

	public TiraDiasVista(Consumer<DiaTira> alSeleccionar) {
		super(6);
		this.alSeleccionar = alSeleccionar;
		getStyleClass().add("tira-dias");
	}

	public void actualizar(List<DiaTira> dias) {
		getChildren().clear();
		for (DiaTira dia : dias) {
			getChildren().add(construirChip(dia));
		}
	}

	private Node construirChip(DiaTira dia) {
		Label numero = new Label(dia.etiquetaNumero());
		numero.getStyleClass().add("chip-dia-numero");
		Label etiqueta = new Label(dia.etiquetaDia());
		etiqueta.getStyleClass().add("chip-dia-etiqueta");

		VBox chip = new VBox(2, numero, etiqueta);
		chip.setAlignment(Pos.CENTER);
		chip.getStyleClass().add("chip-dia");
		if (dia.seleccionado()) {
			chip.getStyleClass().add("chip-dia-activo");
		}
		if (!dia.habilitado()) {
			chip.getStyleClass().add("chip-dia-deshabilitado");
		} else {
			chip.setOnMouseClicked(evento -> alSeleccionar.accept(dia));
		}
		return chip;
	}
}
