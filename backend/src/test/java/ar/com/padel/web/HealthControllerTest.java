package ar.com.padel.web;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.padel.config.SeguridadConfig;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Slice test: solo el controller + seguridad, con el DataSource mockeado (no hace falta
 * Testcontainers acá, GET /health se puede probar con las dos ramas -base ok / caída- sin DB real).
 */
@WebMvcTest(controllers = HealthController.class)
@Import(SeguridadConfig.class)
@TestPropertySource(properties = "info.app.version=0.1.0-test")
class HealthControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private DataSource dataSource;

	@Test
	void baseOk_devuelve200ConEstadoOk() throws Exception {
		simularBaseOk();

		mockMvc.perform(get("/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("ok"))
				.andExpect(jsonPath("$.base").value("ok"))
				.andExpect(jsonPath("$.version").value("0.1.0-test"))
				.andExpect(jsonPath("$.hora").exists());
	}

	@Test
	void baseCaida_devuelve503ConEstadoDegradado() throws Exception {
		when(dataSource.getConnection()).thenThrow(new SQLException("caída simulada"));

		mockMvc.perform(get("/health"))
				.andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.estado").value("degradado"))
				.andExpect(jsonPath("$.base").value("error"));
	}

	@Test
	void healthEsPublico_noPideAutenticacion() throws Exception {
		simularBaseOk();

		mockMvc.perform(get("/health")).andExpect(status().isOk());
	}

	@Test
	void rutaNoPublica_sinAutenticacion_da401() throws Exception {
		mockMvc.perform(get("/cualquier-otra-ruta")).andExpect(status().isUnauthorized());
	}

	private void simularBaseOk() throws SQLException {
		Connection conexion = mock(Connection.class);
		Statement sentencia = mock(Statement.class);
		when(dataSource.getConnection()).thenReturn(conexion);
		when(conexion.createStatement()).thenReturn(sentencia);
	}
}
