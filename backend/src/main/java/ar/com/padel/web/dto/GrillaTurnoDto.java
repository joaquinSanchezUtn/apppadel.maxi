package ar.com.padel.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Un turno dentro de la grilla. {@code inicio}/{@code fin} son fecha y hora completas (no solo
 * hora): un turno con cierre nocturno puede terminar al día siguiente de la fecha consultada.
 */
public record GrillaTurnoDto(
		Long turnoId,
		LocalDateTime inicio,
		LocalDateTime fin,
		EstadoTurnoPublico estado,
		BigDecimal precio,
		boolean esDeLaSesionActual) {
}
