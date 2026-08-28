package ar.com.padel.web.dto;

import java.util.List;

/** Una cancha del complejo, con sus turnos del día pedido ordenados por inicio. */
public record GrillaCanchaDto(
		Long canchaId,
		String nombre,
		boolean techada,
		List<GrillaTurnoDto> turnos) {
}
