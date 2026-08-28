package ar.com.padel.web.dto;

import java.time.LocalDate;
import java.util.List;

/** Respuesta completa de GET /complejos/{slug}/grilla?fecha=. */
public record GrillaResponse(
		String complejoSlug,
		String complejoNombre,
		LocalDate fecha,
		List<GrillaCanchaDto> canchas) {
}
