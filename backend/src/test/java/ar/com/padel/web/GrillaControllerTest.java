package ar.com.padel.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.com.padel.config.SeguridadConfig;
import ar.com.padel.servicio.GrillaService;
import ar.com.padel.servicio.excepcion.ComplejoNoEncontradoException;
import ar.com.padel.servicio.excepcion.FechaFueraDeRangoException;
import ar.com.padel.web.dto.EstadoTurnoPublico;
import ar.com.padel.web.dto.GrillaCanchaDto;
import ar.com.padel.web.dto.GrillaResponse;
import ar.com.padel.web.dto.GrillaTurnoDto;
import ar.com.padel.web.error.ManejadorErroresGlobal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Slice test: solo el controller + seguridad + manejo de errores, con GrillaService mockeado.
 * Cubre lo que le corresponde a la capa HTTP: que la ruta sea pública, el binding de "fecha"
 * y el mapeo de excepciones a status codes (404 / 400).
 */
@WebMvcTest(controllers = GrillaController.class)
@Import({ SeguridadConfig.class, ManejadorErroresGlobal.class })
class GrillaControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private GrillaService grillaService;

	@Test
	void grillaEsPublica_noPideAutenticacion() throws Exception {
		when(grillaService.obtenerGrilla(eq("world-padel-center"), any())).thenReturn(grillaDeEjemplo());

		mockMvc.perform(get("/complejos/world-padel-center/grilla").param("fecha", "2026-03-10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.complejoSlug").value("world-padel-center"))
				.andExpect(jsonPath("$.fecha").value("2026-03-10"))
				.andExpect(jsonPath("$.canchas[0].turnos[0].estado").value("LIBRE"))
				.andExpect(jsonPath("$.canchas[0].turnos[0].inicio").value("2026-03-10T08:00:00"));
	}

	@Test
	void sinParametroFecha_da400() throws Exception {
		mockMvc.perform(get("/complejos/world-padel-center/grilla"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void fechaConFormatoInvalido_da400() throws Exception {
		mockMvc.perform(get("/complejos/world-padel-center/grilla").param("fecha", "10-03-2026"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void complejoInexistente_da404() throws Exception {
		when(grillaService.obtenerGrilla(eq("no-existe"), any()))
				.thenThrow(new ComplejoNoEncontradoException("no-existe"));

		mockMvc.perform(get("/complejos/no-existe/grilla").param("fecha", "2026-03-10"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.type").value("/errores/complejo-no-encontrado"));
	}

	@Test
	void fechaFueraDeRango_da400ConDetalle() throws Exception {
		LocalDate fecha = LocalDate.of(2020, 1, 1);
		when(grillaService.obtenerGrilla(eq("world-padel-center"), eq(fecha)))
				.thenThrow(new FechaFueraDeRangoException(fecha, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 15)));

		mockMvc.perform(get("/complejos/world-padel-center/grilla").param("fecha", "2020-01-01"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.type").value("/errores/fecha-fuera-de-rango"));
	}

	private GrillaResponse grillaDeEjemplo() {
		GrillaTurnoDto turno = new GrillaTurnoDto(1L, LocalDateTime.of(2026, 3, 10, 8, 0),
				LocalDateTime.of(2026, 3, 10, 9, 30), EstadoTurnoPublico.LIBRE, new BigDecimal("1000.00"), false);
		GrillaCanchaDto cancha = new GrillaCanchaDto(1L, "Cancha 1", true, List.of(turno));
		return new GrillaResponse("world-padel-center", "World Pádel Center MDQ", LocalDate.of(2026, 3, 10), List.of(cancha));
	}
}
