package ar.com.padel.desktop.grilla.modelo;

import java.time.LocalTime;

/** Datos del complejo que necesita la pantalla de grilla (no el detalle administrativo). */
public record ComplejoGrilla(
		String slug,
		String nombre,
		String direccion,
		String zona,
		String telefono,
		int duracionTurnoMin,
		int diasAnticipacion,
		LocalTime horaApertura,
		LocalTime horaCierre,
		boolean cierreDiaSiguiente) {
}
