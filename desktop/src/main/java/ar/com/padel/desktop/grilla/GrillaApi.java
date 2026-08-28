package ar.com.padel.desktop.grilla;

import ar.com.padel.desktop.grilla.modelo.GrillaResponse;

/**
 * Puerto sobre el cliente HTTP/generado de la API. El {@link GrillaViewModel} depende solo de
 * esta interfaz, así los tests inyectan una implementación falsa sin red ni JavaFX.
 */
public interface GrillaApi {

	/**
	 * @param fecha ISO {@code YYYY-MM-DD}, o {@code null}/vacío para "sin fecha": el backend
	 *              responde con {@code rango.minima} (regla 1 del ViewModel).
	 */
	GrillaResponse obtenerGrilla(String slug, String fecha) throws GrillaApiException;
}
