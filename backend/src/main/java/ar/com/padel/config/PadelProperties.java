package ar.com.padel.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración propia del dominio de reservas (prefijo {@code padel.*} en application.yml).
 */
@ConfigurationProperties(prefix = "padel")
public record PadelProperties(
	String zona,
	Generacion generacion,
	Reserva reserva
) {

	/** Cuántos días hacia adelante se materializan turnos. */
	public record Generacion(int dias) {}

	/** Reglas de la ventana de reserva: anticipación mínima y horizonte máximo. */
	public record Reserva(int anticipacionMinimaMin, int diasMaximos) {}
}
