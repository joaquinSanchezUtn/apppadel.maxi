package ar.com.padel.desktop.grilla;

import ar.com.padel.desktop.grilla.modelo.CanchaGrilla;
import ar.com.padel.desktop.grilla.modelo.GrillaResponse;
import ar.com.padel.desktop.grilla.modelo.TurnoGrilla;
import java.time.LocalDate;
import java.util.List;

/** Datos ya calculados para pintar, iguales a {@code DerivadosGrilla} de packages/core. */
public record DerivadosGrilla(
		List<DiaTira> dias,
		List<CanchaGrilla> canchas,
		List<TurnoGrilla> turnosVisibles,
		List<TurnosPorCancha> turnosPorCancha,
		int libresVisibles,
		boolean hayTurnos,
		String mensajeVacio) {

	private static final DerivadosGrilla VACIO = new DerivadosGrilla(List.of(), List.of(), List.of(), List.of(), 0,
			false, null);

	static DerivadosGrilla vacio() {
		return VACIO;
	}

	/** Regla 4: {@code turnosVisibles} filtra en memoria, nunca vuelve a pedirle nada a la API. */
	static DerivadosGrilla calcular(EstadoGrilla estado) {
		GrillaResponse grilla = estado.grilla();
		if (grilla == null) {
			return VACIO;
		}

		LocalDate fechaSeleccionada = estado.fecha() != null ? LocalDate.parse(estado.fecha()) : grilla.rango().minima();
		List<DiaTira> dias = FormateoGrilla.construirTiraDias(grilla.rango(), fechaSeleccionada);

		List<CanchaGrilla> canchas = grilla.canchas();
		Long canchaSeleccionada = estado.canchaSeleccionada();

		List<TurnoGrilla> turnosVisibles = canchaSeleccionada == null
				? grilla.turnos()
				: grilla.turnos().stream().filter(t -> canchaSeleccionada.equals(t.canchaId())).toList();

		List<TurnosPorCancha> turnosPorCancha = canchas.stream()
				.map(c -> new TurnosPorCancha(
						c, grilla.turnos().stream().filter(t -> c.id().equals(t.canchaId())).toList()))
				.toList();

		int libresVisibles = canchaSeleccionada == null
				? grilla.resumen().libres()
				: canchas.stream()
						.filter(c -> canchaSeleccionada.equals(c.id()))
						.mapToInt(CanchaGrilla::libres)
						.sum();

		boolean hayTurnos = !turnosVisibles.isEmpty();
		String mensajeVacio = hayTurnos ? null : "No quedan turnos hoy";

		return new DerivadosGrilla(dias, canchas, turnosVisibles, turnosPorCancha, libresVisibles, hayTurnos,
				mensajeVacio);
	}
}
