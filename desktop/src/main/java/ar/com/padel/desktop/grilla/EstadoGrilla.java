package ar.com.padel.desktop.grilla;

import ar.com.padel.desktop.grilla.modelo.GrillaResponse;

/**
 * Estado inmutable del {@link GrillaViewModel}. Mismos campos que {@code EstadoGrilla} de
 * packages/core (TypeScript): {@code canchaSeleccionada == null} significa "todas".
 */
public record EstadoGrilla(
		String slug,
		String fecha,
		Long canchaSeleccionada,
		boolean cargando,
		ErrorGrilla error,
		GrillaResponse grilla) {

	static EstadoGrilla inicial(String slug) {
		return new EstadoGrilla(slug, null, null, false, null, null);
	}
}
