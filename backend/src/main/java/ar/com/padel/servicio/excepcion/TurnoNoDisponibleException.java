package ar.com.padel.servicio.excepcion;

/**
 * El UPDATE atómico (o el índice único de reserva, como red de respaldo) no pudo reservar el
 * turno porque ya no estaba LIBRE. Se traduce a 409.
 */
public class TurnoNoDisponibleException extends RuntimeException {

	private final Long turnoId;

	public TurnoNoDisponibleException(Long turnoId) {
		super("El turno " + turnoId + " ya no está disponible");
		this.turnoId = turnoId;
	}

	public TurnoNoDisponibleException(Long turnoId, Throwable causa) {
		super("El turno " + turnoId + " ya no está disponible", causa);
		this.turnoId = turnoId;
	}

	public Long getTurnoId() {
		return turnoId;
	}
}
