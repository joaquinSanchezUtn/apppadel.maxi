package ar.com.padel.desktop.grilla;

import ar.com.padel.desktop.grilla.modelo.GrillaResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Implementación real de {@link GrillaApi}: {@code GET /complejos/{slug}/grilla?fecha=} contra
 * el backend, con Jackson (los records se mapean por nombre de componente, sin módulos extra).
 */
public class GrillaApiHttp implements GrillaApi {

	private final String baseUrl;
	private final HttpClient cliente;
	private final ObjectMapper mapper;

	public GrillaApiHttp(String baseUrl) {
		this.baseUrl = baseUrl;
		this.cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
		this.mapper = new ObjectMapper().registerModule(new JavaTimeModule());
	}

	@Override
	public GrillaResponse obtenerGrilla(String slug, String fecha) throws GrillaApiException {
		String query = (fecha == null || fecha.isBlank()) ? "" : "?fecha=" + fecha;
		URI uri = URI.create(baseUrl + "/complejos/" + slug + "/grilla" + query);
		HttpRequest peticion = HttpRequest.newBuilder(uri)
				.GET()
				.timeout(Duration.ofSeconds(10))
				.build();
		try {
			HttpResponse<String> respuesta =
					cliente.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			if (respuesta.statusCode() == 404) {
				throw new GrillaApiException(GrillaApiException.Tipo.INEXISTENTE, "No encontramos ese complejo");
			}
			if (respuesta.statusCode() == 400) {
				throw new GrillaApiException(
						GrillaApiException.Tipo.FUERA_DE_RANGO, "La fecha pedida está fuera de rango");
			}
			if (respuesta.statusCode() >= 400) {
				throw new GrillaApiException(
						GrillaApiException.Tipo.RED, "Error del servidor (" + respuesta.statusCode() + ")");
			}
			return mapper.readValue(respuesta.body(), GrillaResponse.class);
		} catch (IOException | InterruptedException excepcion) {
			throw new GrillaApiException(
					GrillaApiException.Tipo.RED, "No se pudo conectar con el servidor", excepcion);
		} catch (RuntimeException excepcion) {
			// Errores de parseo de Jackson u otros inesperados: se tratan como error de red,
			// nunca se propagan crudos al ViewModel (regla 8: el error se clasifica).
			throw new GrillaApiException(GrillaApiException.Tipo.RED, "Respuesta inválida del servidor", excepcion);
		}
	}
}
