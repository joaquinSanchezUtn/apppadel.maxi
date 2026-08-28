package ar.com.padel.web;

import ar.com.padel.web.dto.HealthResponse;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint propio y público de salud (Actuator queda aparte para infra, sin contrato para clientes).
 * Es lo que consumen el "hola" de React y el de JavaFX para probar de punta a punta el pipeline
 * OpenAPI -> tipos TS -> cliente Java.
 */
@RestController
public class HealthController {

	private final DataSource dataSource;
	private final String version;

	public HealthController(DataSource dataSource, @Value("${info.app.version}") String version) {
		this.dataSource = dataSource;
		this.version = version;
	}

	@GetMapping("/health")
	public ResponseEntity<HealthResponse> health() {
		if (baseResponde()) {
			return ResponseEntity.ok(HealthResponse.ok(version));
		}
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(HealthResponse.degradado(version));
	}

	private boolean baseResponde() {
		try (Connection conexion = dataSource.getConnection();
				Statement sentencia = conexion.createStatement()) {
			sentencia.execute("SELECT 1");
			return true;
		} catch (SQLException excepcion) {
			return false;
		}
	}
}
