package ar.com.padel.apoyo;

import ar.com.padel.dominio.Cancha;
import ar.com.padel.dominio.Complejo;
import ar.com.padel.dominio.Jugador;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

/** Fábricas de entidades para tests: cada test arma sus propios datos, nunca depende del seed. */
public final class DatosDePrueba {

	private static final AtomicInteger SECUENCIA = new AtomicInteger();

	private DatosDePrueba() {
	}

	public static Complejo complejo(LocalTime apertura, LocalTime cierre, int duracionMin) {
		return complejo(apertura, cierre, false, duracionMin, 14);
	}

	/** Variante con cierre que cruza medianoche, para los tests del Paso 1 (grilla). */
	public static Complejo complejoConCierreNocturno(LocalTime apertura, LocalTime cierre, int duracionMin) {
		return complejo(apertura, cierre, true, duracionMin, 14);
	}

	public static Complejo complejo(LocalTime apertura, LocalTime cierre, boolean cierreDiaSiguiente,
			int duracionMin, int diasAnticipacion) {
		int n = SECUENCIA.incrementAndGet();
		return new Complejo("complejo-test-" + n, "Complejo de prueba " + n, "Calle Falsa " + n, "Zona test", null,
				apertura, cierre, cierreDiaSiguiente, duracionMin, diasAnticipacion);
	}

	public static Cancha cancha(Complejo complejo) {
		int n = SECUENCIA.incrementAndGet();
		return new Cancha(complejo, "Cancha " + n, false);
	}

	public static Jugador jugador() {
		int n = SECUENCIA.incrementAndGet();
		return new Jugador("sub-test-" + n, "Jugador " + n, "jugador" + n + "@test.local", null);
	}
}
