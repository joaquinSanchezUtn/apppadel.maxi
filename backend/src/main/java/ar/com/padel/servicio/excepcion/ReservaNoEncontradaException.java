package ar.com.padel.servicio.excepcion;

/** La reserva a cancelar no existe. Se traduce a 404. */
public class ReservaNoEncontradaException extends RuntimeException {

	public ReservaNoEncontradaException(Long reservaId) {
		super("No existe la reserva " + reservaId);
	}
}
