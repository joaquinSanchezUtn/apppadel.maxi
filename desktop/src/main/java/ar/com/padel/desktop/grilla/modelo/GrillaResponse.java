package ar.com.padel.desktop.grilla.modelo;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Respuesta completa de {@code GET /complejos/{slug}/grilla?fecha=}. Mismo contrato que
 * {@code GrillaResponse} de {@code packages/core} (spec del arquitecto, Paso 1, B2/B4).
 * {@code turnos} viene ordenado por inicio y, a igual inicio, por nombre de cancha: el cliente
 * nunca reordena.
 */
public record GrillaResponse(
		ComplejoGrilla complejo,
		LocalDate fecha,
		String zonaHoraria,
		OffsetDateTime generadoEn,
		RangoFechas rango,
		List<CanchaGrilla> canchas,
		List<TurnoGrilla> turnos,
		ResumenGrilla resumen) {
}
