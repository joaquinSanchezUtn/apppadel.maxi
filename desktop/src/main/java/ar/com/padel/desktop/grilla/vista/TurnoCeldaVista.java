package ar.com.padel.desktop.grilla.vista;

import ar.com.padel.desktop.grilla.FormateoGrilla;
import ar.com.padel.desktop.grilla.modelo.EstadoTurnoPublico;
import ar.com.padel.desktop.grilla.modelo.TurnoGrilla;
import java.util.function.Consumer;
import javafx.scene.control.Button;

/**
 * Una celda de la matriz (DISENO.md §7): mismos seis estados y mismos tokens que la fila
 * {@code ListaTurnos} de la web. {@code styleClass} {@code turno-libre|turno-ocupado|
 * turno-bloqueado|turno-pasado|turno-mia}, definidas en {@code componentes.css}.
 */
public class TurnoCeldaVista extends Button {

	public TurnoCeldaVista(TurnoGrilla turno, boolean seleccionada, Consumer<TurnoGrilla> alClic) {
		super(FormateoGrilla.formatearPrecio(turno.precio()));
		getStyleClass().add("celda");
		getStyleClass().add(claseDeEstado(turno));
		if (seleccionada && turno.estado() == EstadoTurnoPublico.LIBRE) {
			getStyleClass().add("turno-seleccionado");
		}
		setMaxWidth(Double.MAX_VALUE);
		setMaxHeight(Double.MAX_VALUE);
		setOnAction(evento -> alClic.accept(turno));
	}

	private static String claseDeEstado(TurnoGrilla turno) {
		if (turno.estado() == EstadoTurnoPublico.PASADO) {
			return "turno-pasado";
		}
		if (turno.estado() == EstadoTurnoPublico.OCUPADO && turno.esMia()) {
			return "turno-mia";
		}
		return switch (turno.estado()) {
			case LIBRE -> "turno-libre";
			case OCUPADO -> "turno-ocupado";
			case BLOQUEADO -> "turno-bloqueado";
			case PASADO -> "turno-pasado";
		};
	}
}
