package ar.com.padel.dominio.convertidor;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import org.junit.jupiter.api.Test;

class DiaSemanaConverterTest {

	private final DiaSemanaConverter conversor = new DiaSemanaConverter();

	@Test
	void convierteLunesAUno() {
		assertThat(conversor.convertToDatabaseColumn(DayOfWeek.MONDAY)).isEqualTo(1);
	}

	@Test
	void convierteDomingoASiete() {
		assertThat(conversor.convertToDatabaseColumn(DayOfWeek.SUNDAY)).isEqualTo(7);
	}

	@Test
	void convierteUnoALunes() {
		assertThat(conversor.convertToEntityAttribute(1)).isEqualTo(DayOfWeek.MONDAY);
	}

	@Test
	void convierteSieteADomingo() {
		assertThat(conversor.convertToEntityAttribute(7)).isEqualTo(DayOfWeek.SUNDAY);
	}

	@Test
	void nullVaYVuelveComoNull() {
		assertThat(conversor.convertToDatabaseColumn(null)).isNull();
		assertThat(conversor.convertToEntityAttribute(null)).isNull();
	}
}
