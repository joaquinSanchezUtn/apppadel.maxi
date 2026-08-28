package ar.com.padel.desktop.grilla;

import ar.com.padel.desktop.grilla.modelo.GrillaResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Doble de test de {@link GrillaApi}: sin red ni JavaFX. Permite programar una respuesta o un
 * error por fecha, y un {@code hook} que se ejecuta justo antes de responder — así se puede
 * simular, con ejecutores síncronos, una respuesta que "llega" mientras otra petición ya está en
 * vuelo (regla 3 del ViewModel).
 */
class FakeGrillaApi implements GrillaApi {

	private final Map<String, GrillaResponse> respuestas = new HashMap<>();
	private final Map<String, GrillaApiException> errores = new HashMap<>();
	private final List<String> pedidos = new ArrayList<>();
	private Consumer<String> antesDeResponder = fecha -> {
	};

	void responder(String fecha, GrillaResponse respuesta) {
		respuestas.put(clave(fecha), respuesta);
	}

	void fallar(String fecha, GrillaApiException error) {
		errores.put(clave(fecha), error);
	}

	void alConsultar(Consumer<String> hook) {
		this.antesDeResponder = hook;
	}

	List<String> pedidos() {
		return pedidos;
	}

	private static String clave(String fecha) {
		return fecha == null ? "" : fecha;
	}

	@Override
	public GrillaResponse obtenerGrilla(String slug, String fecha) throws GrillaApiException {
		pedidos.add(fecha);
		String clave = clave(fecha);
		antesDeResponder.accept(clave);
		if (errores.containsKey(clave)) {
			throw errores.get(clave);
		}
		GrillaResponse respuesta = respuestas.get(clave);
		if (respuesta == null) {
			throw new IllegalStateException("No hay respuesta fake programada para fecha=" + fecha);
		}
		return respuesta;
	}
}
