package ar.com.padel.servicio.excepcion;

/** El turno solicitado no existe. Se traduce a 404. */
public class TurnoNoEncontradoException extends RuntimeException {

	private final Long turnoId;

	public TurnoNoEncontradoException(Long turnoId) {
		super("No existe el turno " + turnoId);
		this.turnoId = turnoId;
	}

	public Long getTurnoId() {
		return turnoId;
	}
}
