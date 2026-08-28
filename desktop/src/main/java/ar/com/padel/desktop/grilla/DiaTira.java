package ar.com.padel.desktop.grilla;

import java.time.LocalDate;

/** Un chip de la tira de días. {@code habilitado=false} fuera del rango de anticipación. */
public record DiaTira(
		LocalDate fecha, String etiquetaDia, String etiquetaNumero, boolean seleccionado, boolean habilitado) {
}
