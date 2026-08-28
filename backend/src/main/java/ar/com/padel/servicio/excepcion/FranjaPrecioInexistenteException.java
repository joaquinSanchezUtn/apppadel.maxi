package ar.com.padel.servicio.excepcion;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Ninguna PrecioFranja cubre el horario a generar. Decisión (b) del arquitecto: sin fallback,
 * el generador falla ruidoso en vez de asumir un precio_base. El seed cubre el horario completo,
 * así que en dev esto no bloquea el Paso 0.
 */
public class FranjaPrecioInexistenteException extends RuntimeException {

	public FranjaPrecioInexistenteException(Long canchaId, DayOfWeek diaSemana, LocalTime hora) {
		super("La cancha " + canchaId + " no tiene precio_franja que cubra " + diaSemana + " " + hora);
	}
}
