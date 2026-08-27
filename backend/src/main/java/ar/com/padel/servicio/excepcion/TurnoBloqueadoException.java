package ar.com.padel.servicio.excepcion;

/** El turno está BLOQUEADO por el complejo. Se traduce a 409 con un detalle distinto al de "no disponible". */
public class TurnoBloqueadoException extends RuntimeException {

	private final Long turnoId;

	public TurnoBloqueadoException(Long turnoId) {
		super("El turno " + turnoId + " está bloqueado por el complejo");
		this.turnoId = turnoId;
	}

	public Long getTurnoId() {
		return turnoId;
	}
}
