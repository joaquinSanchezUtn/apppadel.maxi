package ar.com.padel.web.dto;

import java.time.Instant;

/** Cuerpo de respuesta de GET /health. */
public record HealthResponse(String estado, String version, String base, Instant hora) {

	public static HealthResponse ok(String version) {
		return new HealthResponse("ok", version, "ok", Instant.now());
	}

	public static HealthResponse degradado(String version) {
		return new HealthResponse("degradado", version, "error", Instant.now());
	}
}
