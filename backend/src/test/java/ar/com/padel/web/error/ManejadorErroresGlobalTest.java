package ar.com.padel.web.error;

import static org.assertj.core.api.Assertions.assertThat;

import ar.com.padel.servicio.excepcion.ReservaInvalidaException;
import ar.com.padel.servicio.excepcion.ReservaNoEncontradaException;
import ar.com.padel.servicio.excepcion.TurnoBloqueadoException;
import ar.com.padel.servicio.excepcion.TurnoNoDisponibleException;
import ar.com.padel.servicio.excepcion.TurnoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class ManejadorErroresGlobalTest {

	private final ManejadorErroresGlobal manejador = new ManejadorErroresGlobal();

	@Test
	void turnoNoEncontrado_da404() {
		ProblemDetail detalle = manejador.manejarTurnoNoEncontrado(new TurnoNoEncontradoException(99L));
		assertThat(detalle.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
		assertThat(detalle.getProperties()).containsEntry("turnoId", 99L);
	}

	@Test
	void reservaNoEncontrada_da404() {
		ProblemDetail detalle = manejador.manejarReservaNoEncontrada(new ReservaNoEncontradaException(5L));
		assertThat(detalle.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
	}

	@Test
	void turnoNoDisponible_da409ConTurnoId() {
		ProblemDetail detalle = manejador.manejarTurnoNoDisponible(new TurnoNoDisponibleException(7L));
		assertThat(detalle.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
		assertThat(detalle.getType().toString()).isEqualTo("/errores/turno-no-disponible");
		assertThat(detalle.getProperties()).containsEntry("turnoId", 7L);
	}

	@Test
	void turnoBloqueado_da409ConTipoDistinto() {
		ProblemDetail detalle = manejador.manejarTurnoBloqueado(new TurnoBloqueadoException(3L));
		assertThat(detalle.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
		assertThat(detalle.getType().toString()).isEqualTo("/errores/turno-bloqueado");
	}

	@Test
	void reservaInvalida_da422() {
		ProblemDetail detalle = manejador.manejarReservaInvalida(new ReservaInvalidaException("anticipación insuficiente"));
		assertThat(detalle.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY.value());
		assertThat(detalle.getDetail()).isEqualTo("anticipación insuficiente");
	}
}
