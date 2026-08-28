package ar.com.padel.dominio;

/** Estado de una reserva. AUSENTE se usa recién en v1 (strikes). */
public enum EstadoReserva {
	CONFIRMADA,
	CANCELADA,
	AUSENTE
}
