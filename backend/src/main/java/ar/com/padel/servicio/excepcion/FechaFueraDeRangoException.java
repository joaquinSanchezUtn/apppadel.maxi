package ar.com.padel.servicio.excepcion;

import java.time.LocalDate;

/**
 * La fecha pedida para la grilla está fuera de la ventana reservable del complejo: antes de hoy
 * o más allá de sus días de anticipación. Se traduce a 400 (no es una carrera, es un pedido inválido).
 */
public class FechaFueraDeRangoException extends RuntimeException {

	private final LocalDate fecha;
	private final LocalDate minima;
	private final LocalDate maxima;

	public FechaFueraDeRangoException(LocalDate fecha, LocalDate minima, LocalDate maxima) {
		super("La fecha " + fecha + " está fuera del rango reservable [" + minima + ", " + maxima + "]");
		this.fecha = fecha;
		this.minima = minima;
		this.maxima = maxima;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public LocalDate getMinima() {
		return minima;
	}

	public LocalDate getMaxima() {
		return maxima;
	}
}
