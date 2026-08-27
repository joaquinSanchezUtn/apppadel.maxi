package ar.com.padel.servicio.excepcion;

/**
 * Violación de una regla de negocio que NO es una carrera (anticipación mínima, horizonte máximo,
 * cancha inactiva, reserva ya cancelada, etc). Se traduce a 422, nunca a 409.
 */
public class ReservaInvalidaException extends RuntimeException {

	public ReservaInvalidaException(String mensaje) {
		super(mensaje);
	}
}
