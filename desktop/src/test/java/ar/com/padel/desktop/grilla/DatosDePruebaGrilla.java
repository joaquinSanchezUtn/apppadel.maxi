package ar.com.padel.desktop.grilla;

import ar.com.padel.desktop.grilla.modelo.CanchaGrilla;
import ar.com.padel.desktop.grilla.modelo.ComplejoGrilla;
import ar.com.padel.desktop.grilla.modelo.EstadoTurnoPublico;
import ar.com.padel.desktop.grilla.modelo.GrillaResponse;
import ar.com.padel.desktop.grilla.modelo.RangoFechas;
import ar.com.padel.desktop.grilla.modelo.ResumenGrilla;
import ar.com.padel.desktop.grilla.modelo.TurnoGrilla;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

/** Constructores mínimos de {@code GrillaResponse} y sus piezas, solo para estos tests. */
final class DatosDePruebaGrilla {

	private DatosDePruebaGrilla() {
	}

	static GrillaResponse grilla(LocalDate fecha, RangoFechas rango, List<CanchaGrilla> canchas,
			List<TurnoGrilla> turnos) {
		long libres = turnos.stream().filter(t -> t.estado() == EstadoTurnoPublico.LIBRE).count();
		ComplejoGrilla complejo = new ComplejoGrilla("world-padel-center", "World Padel Center", "Falsa 123",
				"Zona Norte", "223-0000000", 90, 14, LocalTime.of(8, 0), LocalTime.of(0, 30), true);
		return new GrillaResponse(complejo, fecha, "America/Argentina/Buenos_Aires", OffsetDateTime.now(), rango,
				canchas, turnos, new ResumenGrilla(turnos.size(), (int) libres));
	}

	static CanchaGrilla cancha(long id, String nombre, int libres) {
		return new CanchaGrilla(id, nombre, false, libres);
	}

	static TurnoGrilla turno(
			long id, long canchaId, LocalDateTime inicio, EstadoTurnoPublico estado, double precio, boolean esMia) {
		LocalDateTime fin = inicio.plusMinutes(90);
		boolean cruzaMedianoche = fin.toLocalDate().isAfter(inicio.toLocalDate());
		return new TurnoGrilla(id, canchaId, inicio, fin, inicio.toLocalTime().toString(), fin.toLocalTime().toString(),
				cruzaMedianoche, estado, BigDecimal.valueOf(precio), esMia);
	}
}
