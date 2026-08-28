package ar.com.padel.desktop.grilla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.com.padel.desktop.grilla.modelo.EstadoTurnoPublico;
import ar.com.padel.desktop.grilla.modelo.RangoFechas;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Funciones puras de {@link FormateoGrilla}: mismos casos que
 * {@code packages/core/src/grilla/formato.test.ts} (spec del arquitecto B4). El string tiene que
 * salir idéntico en los dos lenguajes para el mismo valor de entrada.
 */
class FormateoGrillaTest {

	@Test
	void formatearPrecioSinDecimales() {
		assertEquals("$34.000", FormateoGrilla.formatearPrecio(new BigDecimal("34000")));
	}

	@Test
	void formatearPrecioConDecimales() {
		assertEquals("$28.500,50", FormateoGrilla.formatearPrecio(new BigDecimal("28500.5")));
	}

	@Test
	void formatearPrecioCero() {
		assertEquals("$0", FormateoGrilla.formatearPrecio(BigDecimal.ZERO));
	}

	@Test
	void formatearPrecioAgrupaMillones() {
		assertEquals("$1.234.567,90", FormateoGrilla.formatearPrecio(new BigDecimal("1234567.9")));
	}

	@Test
	void formatearHora() {
		assertEquals("23:00", FormateoGrilla.formatearHora("2026-08-27T23:00:00"));
	}

	@Test
	void formatearRangoHorarioSinCruzarMedianoche() {
		assertEquals("18:30 – 20:00", FormateoGrilla.formatearRangoHorario("18:30", "20:00", false));
	}

	@Test
	void formatearRangoHorarioCruzandoMedianoche() {
		assertEquals("23:00 – 00:30 +1", FormateoGrilla.formatearRangoHorario("23:00", "00:30", true));
	}

	@Test
	void etiquetaEstado() {
		assertEquals("Libre", FormateoGrilla.etiquetaEstado(EstadoTurnoPublico.LIBRE, false));
		assertEquals("Ocupado", FormateoGrilla.etiquetaEstado(EstadoTurnoPublico.OCUPADO, false));
		assertEquals("Tu reserva", FormateoGrilla.etiquetaEstado(EstadoTurnoPublico.OCUPADO, true));
		assertEquals("Bloqueado", FormateoGrilla.etiquetaEstado(EstadoTurnoPublico.BLOQUEADO, false));
		assertEquals("Pasado", FormateoGrilla.etiquetaEstado(EstadoTurnoPublico.PASADO, false));
		// PASADO no lo pisa esMia: un turno propio que ya pasó sigue viéndose "Pasado".
		assertEquals("Pasado", FormateoGrilla.etiquetaEstado(EstadoTurnoPublico.PASADO, true));
	}

	@Test
	void construirTiraDiasRangoCompletoTieneSieteItems() {
		RangoFechas rango = new RangoFechas(LocalDate.of(2026, 8, 27), LocalDate.of(2026, 9, 10));
		List<DiaTira> dias = FormateoGrilla.construirTiraDias(rango, rango.minima());

		assertEquals(7, dias.size());
		assertEquals("Hoy", dias.get(0).etiquetaDia());
		assertEquals("Mañana", dias.get(1).etiquetaDia());
		assertEquals("Sáb", dias.get(2).etiquetaDia());
		assertEquals("Dom", dias.get(3).etiquetaDia());
		assertEquals("Lun", dias.get(4).etiquetaDia());
		assertEquals("Mar", dias.get(5).etiquetaDia());
		assertEquals("Mié", dias.get(6).etiquetaDia());
		assertEquals(LocalDate.of(2026, 9, 2), dias.get(6).fecha());
		assertTrue(dias.stream().allMatch(DiaTira::habilitado));
	}

	@Test
	void construirTiraDiasRangoCortoTruncaYDeshabilitaFueraDeRango() {
		// La anticipación del complejo alcanza solo hasta 6 días: la tira tiene menos de 7 chips
		// en vez de mostrar días que la API rechazaría con 400.
		RangoFechas rango = new RangoFechas(LocalDate.of(2026, 8, 27), LocalDate.of(2026, 9, 1));
		List<DiaTira> dias = FormateoGrilla.construirTiraDias(rango, rango.minima());

		assertEquals(6, dias.size());
		assertEquals(LocalDate.of(2026, 9, 1), dias.get(5).fecha());
		assertTrue(dias.stream().allMatch(DiaTira::habilitado));

		DiaTira ultimo = dias.get(dias.size() - 1);
		assertTrue(!ultimo.fecha().isAfter(rango.maxima()));
	}
}
