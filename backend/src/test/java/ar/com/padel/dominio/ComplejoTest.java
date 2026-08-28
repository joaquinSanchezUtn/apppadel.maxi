package ar.com.padel.dominio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

/** Cubre cierreDe() y minutosDeJornada(), el corazón del cierre que cruza medianoche (Paso 1). */
class ComplejoTest {

	@Test
	void cierreDe_sinCruzarMedianoche_cierraElMismoDia() {
		Complejo complejo = complejo(LocalTime.of(8, 0), LocalTime.of(23, 0), false);

		LocalDateTime cierre = complejo.cierreDe(LocalDate.of(2026, 3, 10));

		assertThat(cierre).isEqualTo(LocalDateTime.of(2026, 3, 10, 23, 0));
	}

	@Test
	void cierreDe_conCruceDeMedianoche_cierraElDiaSiguiente() {
		Complejo complejo = complejo(LocalTime.of(8, 0), LocalTime.of(0, 30), true);

		LocalDateTime cierre = complejo.cierreDe(LocalDate.of(2026, 3, 10));

		assertThat(cierre).isEqualTo(LocalDateTime.of(2026, 3, 11, 0, 30));
	}

	@Test
	void cierreDe_complejoDe24Horas_cierraJustoALaMedianocheSiguiente() {
		// Kongo: abre 00:00 y "cierra" a las 24:00, que se guarda como 00:00 del día siguiente.
		Complejo complejo = complejo(LocalTime.of(0, 0), LocalTime.of(0, 0), true);

		LocalDateTime cierre = complejo.cierreDe(LocalDate.of(2026, 3, 10));

		assertThat(cierre).isEqualTo(LocalDateTime.of(2026, 3, 11, 0, 0));
	}

	@Test
	void minutosDeJornada_sinCruzarMedianoche() {
		Complejo complejo = complejo(LocalTime.of(8, 0), LocalTime.of(23, 0), false);

		assertThat(complejo.minutosDeJornada()).isEqualTo(15 * 60);
	}

	@Test
	void minutosDeJornada_conCruceDeMedianoche() {
		Complejo complejo = complejo(LocalTime.of(8, 0), LocalTime.of(0, 30), true);

		// De 08:00 a 00:30 del día siguiente: 16 horas y media.
		assertThat(complejo.minutosDeJornada()).isEqualTo(16 * 60 + 30);
	}

	@Test
	void minutosDeJornada_complejoDe24Horas() {
		Complejo complejo = complejo(LocalTime.of(0, 0), LocalTime.of(0, 0), true);

		assertThat(complejo.minutosDeJornada()).isEqualTo(24 * 60);
	}

	private Complejo complejo(LocalTime apertura, LocalTime cierre, boolean cierreDiaSiguiente) {
		return new Complejo("complejo-test", "Complejo de prueba", "Calle Falsa 123", "Zona test", null,
				apertura, cierre, cierreDiaSiguiente, 90, 14);
	}
}
