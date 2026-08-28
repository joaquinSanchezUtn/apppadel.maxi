package ar.com.padel.web.error;

import ar.com.padel.servicio.excepcion.ComplejoNoEncontradoException;
import ar.com.padel.servicio.excepcion.FechaFueraDeRangoException;
import ar.com.padel.servicio.excepcion.ReservaInvalidaException;
import ar.com.padel.servicio.excepcion.ReservaNoEncontradaException;
import ar.com.padel.servicio.excepcion.TurnoBloqueadoException;
import ar.com.padel.servicio.excepcion.TurnoNoDisponibleException;
import ar.com.padel.servicio.excepcion.TurnoNoEncontradoException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduce las excepciones de negocio a respuestas RFC 7807 (ProblemDetail).
 * 404 para "no existe", 409 para conflictos de concurrencia/estado, 422 para reglas de negocio
 * que no son una carrera (anticipación, horizonte máximo, cancha inactiva, etc).
 */
@RestControllerAdvice
public class ManejadorErroresGlobal {

	@ExceptionHandler(TurnoNoEncontradoException.class)
	public ProblemDetail manejarTurnoNoEncontrado(TurnoNoEncontradoException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, excepcion.getMessage());
		detalle.setType(URI.create("/errores/turno-no-encontrado"));
		detalle.setTitle("Turno no encontrado");
		detalle.setProperty("turnoId", excepcion.getTurnoId());
		return detalle;
	}

	@ExceptionHandler(ReservaNoEncontradaException.class)
	public ProblemDetail manejarReservaNoEncontrada(ReservaNoEncontradaException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, excepcion.getMessage());
		detalle.setType(URI.create("/errores/reserva-no-encontrada"));
		detalle.setTitle("Reserva no encontrada");
		return detalle;
	}

	@ExceptionHandler(TurnoNoDisponibleException.class)
	public ProblemDetail manejarTurnoNoDisponible(TurnoNoDisponibleException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, excepcion.getMessage());
		detalle.setType(URI.create("/errores/turno-no-disponible"));
		detalle.setTitle("Turno no disponible");
		detalle.setProperty("turnoId", excepcion.getTurnoId());
		return detalle;
	}

	@ExceptionHandler(TurnoBloqueadoException.class)
	public ProblemDetail manejarTurnoBloqueado(TurnoBloqueadoException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, excepcion.getMessage());
		detalle.setType(URI.create("/errores/turno-bloqueado"));
		detalle.setTitle("Turno bloqueado");
		detalle.setProperty("turnoId", excepcion.getTurnoId());
		return detalle;
	}

	@ExceptionHandler(ReservaInvalidaException.class)
	public ProblemDetail manejarReservaInvalida(ReservaInvalidaException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, excepcion.getMessage());
		detalle.setType(URI.create("/errores/reserva-invalida"));
		detalle.setTitle("Reserva inválida");
		return detalle;
	}

	@ExceptionHandler(ComplejoNoEncontradoException.class)
	public ProblemDetail manejarComplejoNoEncontrado(ComplejoNoEncontradoException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, excepcion.getMessage());
		detalle.setType(URI.create("/errores/complejo-no-encontrado"));
		detalle.setTitle("Complejo no encontrado");
		detalle.setProperty("slug", excepcion.getSlug());
		return detalle;
	}

	@ExceptionHandler(FechaFueraDeRangoException.class)
	public ProblemDetail manejarFechaFueraDeRango(FechaFueraDeRangoException excepcion) {
		ProblemDetail detalle = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, excepcion.getMessage());
		detalle.setType(URI.create("/errores/fecha-fuera-de-rango"));
		detalle.setTitle("Fecha fuera de rango");
		detalle.setProperty("fecha", excepcion.getFecha());
		detalle.setProperty("minima", excepcion.getMinima());
		detalle.setProperty("maxima", excepcion.getMaxima());
		return detalle;
	}
}
