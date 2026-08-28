package ar.com.padel.desktop.grilla.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Un turno de la grilla. {@code esMia} nunca viene acompañado de datos del jugador (ni nombre,
 * ni email, ni id de reserva): eso lo garantiza el backend, no el cliente.
 */
public record TurnoGrilla(
		Long id,
		Long canchaId,
		LocalDateTime inicio,
		LocalDateTime fin,
		String horaInicio,
		String horaFin,
		boolean cruzaMedianoche,
		EstadoTurnoPublico estado,
		BigDecimal precio,
		boolean esMia) {
}
