package ar.com.padel.desktop.grilla;

/**
 * Error de {@link GrillaApi}, ya clasificado (regla 8 del ViewModel): el cliente nunca vuelve a
 * mirar el código HTTP, solo el {@link Tipo}.
 */
public class GrillaApiException extends Exception {

	/** Mismos tres valores que {@code ErrorGrilla['tipo']} en packages/core. */
	public enum Tipo {
		RED,
		FUERA_DE_RANGO,
		INEXISTENTE
	}

	private final Tipo tipo;

	public GrillaApiException(Tipo tipo, String mensaje) {
		super(mensaje);
		this.tipo = tipo;
	}

	public GrillaApiException(Tipo tipo, String mensaje, Throwable causa) {
		super(mensaje, causa);
		this.tipo = tipo;
	}

	public Tipo tipo() {
		return tipo;
	}
}
