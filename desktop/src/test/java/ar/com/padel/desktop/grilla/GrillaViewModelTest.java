package ar.com.padel.desktop.grilla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.com.padel.desktop.grilla.modelo.CanchaGrilla;
import ar.com.padel.desktop.grilla.modelo.EstadoTurnoPublico;
import ar.com.padel.desktop.grilla.modelo.GrillaResponse;
import ar.com.padel.desktop.grilla.modelo.RangoFechas;
import ar.com.padel.desktop.grilla.modelo.TurnoGrilla;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Las mismas 8 reglas de comportamiento que {@code packages/core/src/grilla} (spec del
 * arquitecto, Paso 1, B4), con los mismos nombres de test. Ejecutor de fondo y publicador en UI
 * son {@code Runnable::run}: no hace falta JavaFX ni TestFX para probar el ViewModel.
 */
class GrillaViewModelTest {

	private static final String SLUG = "world-padel-center";
	private static final RangoFechas RANGO = new RangoFechas(LocalDate.of(2026, 8, 27), LocalDate.of(2026, 9, 10));

	private final List<TurnoGrilla> elegidos = new ArrayList<>();

	private GrillaViewModel crearViewModel(GrillaApi api) {
		return new GrillaViewModel(SLUG, api, Runnable::run, Runnable::run, elegidos::add);
	}

	@Test
	void sinFechaArrancaEnHoyDelBackend() {
		FakeGrillaApi api = new FakeGrillaApi();
		GrillaResponse respuesta = DatosDePruebaGrilla.grilla(RANGO.minima(), RANGO, List.of(), List.of());
		api.responder(null, respuesta);

		GrillaViewModel vm = crearViewModel(api);

		assertEquals(RANGO.minima().toString(), vm.getEstado().fecha());
		assertSame(respuesta, vm.getEstado().grilla());
		assertFalse(vm.getEstado().cargando());
		assertEquals(1, api.pedidos().size());
		assertNull(api.pedidos().get(0));
	}

	@Test
	void tiraDeDiasSaleDelRango() {
		FakeGrillaApi api = new FakeGrillaApi();
		api.responder(null, DatosDePruebaGrilla.grilla(RANGO.minima(), RANGO, List.of(), List.of()));
		GrillaViewModel vm = crearViewModel(api);

		List<DiaTira> dias = vm.getDerivados().dias();

		assertEquals(7, dias.size());
		assertEquals("Hoy", dias.get(0).etiquetaDia());
		assertEquals("Mañana", dias.get(1).etiquetaDia());
		assertTrue(dias.stream().allMatch(DiaTira::habilitado));
	}

	@Test
	void cambiarFechaNoParpadeaYDescartaRespuestasFueraDeOrden() {
		FakeGrillaApi api = new FakeGrillaApi();
		GrillaResponse grillaInicial = DatosDePruebaGrilla.grilla(RANGO.minima(), RANGO, List.of(), List.of());
		api.responder(null, grillaInicial);
		GrillaViewModel vm = crearViewModel(api);

		GrillaResponse grillaA = DatosDePruebaGrilla.grilla(LocalDate.of(2026, 8, 28), RANGO, List.of(), List.of());
		GrillaResponse grillaB = DatosDePruebaGrilla.grilla(LocalDate.of(2026, 8, 29), RANGO, List.of(), List.of());
		api.responder("2026-08-28", grillaA);
		api.responder("2026-08-29", grillaB);

		// Mientras se resuelve la petición de "28", el usuario ya pidió "29" (simulado con el
		// hook, porque el ejecutor de test es síncrono): la respuesta de "28" llega después y
		// tiene que descartarse.
		List<EstadoGrilla> estadoDuranteLaCarga = new ArrayList<>();
		api.alConsultar(fecha -> {
			if ("2026-08-28".equals(fecha)) {
				estadoDuranteLaCarga.add(vm.getEstado());
				vm.seleccionarFecha("2026-08-29");
			}
		});

		vm.seleccionarFecha("2026-08-28");

		assertTrue(estadoDuranteLaCarga.get(0).cargando());
		assertNull(estadoDuranteLaCarga.get(0).error());
		assertSame(grillaInicial, estadoDuranteLaCarga.get(0).grilla());

		assertEquals("2026-08-29", vm.getEstado().fecha());
		assertSame(grillaB, vm.getEstado().grilla());
	}

	@Test
	void cambiarCanchaNoPegaARed() {
		FakeGrillaApi api = new FakeGrillaApi();
		List<CanchaGrilla> canchas =
				List.of(DatosDePruebaGrilla.cancha(1L, "Cancha 1", 1), DatosDePruebaGrilla.cancha(2L, "Cancha 2", 1));
		List<TurnoGrilla> turnos = List.of(
				DatosDePruebaGrilla.turno(
						10L, 1L, LocalDateTime.of(2026, 8, 27, 10, 0), EstadoTurnoPublico.LIBRE, 1000, false),
				DatosDePruebaGrilla.turno(
						11L, 2L, LocalDateTime.of(2026, 8, 27, 10, 0), EstadoTurnoPublico.LIBRE, 1000, false));
		api.responder(null, DatosDePruebaGrilla.grilla(RANGO.minima(), RANGO, canchas, turnos));
		GrillaViewModel vm = crearViewModel(api);

		int pedidosAntes = api.pedidos().size();
		vm.seleccionarCancha(2L);

		assertEquals(pedidosAntes, api.pedidos().size());
		assertEquals(2L, vm.getEstado().canchaSeleccionada());
		assertEquals(1, vm.getDerivados().turnosVisibles().size());
		assertEquals(11L, vm.getDerivados().turnosVisibles().get(0).id());
	}

	@Test
	void canchaSeleccionadaInvalidaSeCaeConGracia() {
		FakeGrillaApi api = new FakeGrillaApi();
		List<CanchaGrilla> canchasDia1 =
				List.of(DatosDePruebaGrilla.cancha(1L, "Cancha 1", 1), DatosDePruebaGrilla.cancha(2L, "Cancha 2", 1));
		api.responder(null, DatosDePruebaGrilla.grilla(RANGO.minima(), RANGO, canchasDia1, List.of()));
		GrillaViewModel vm = crearViewModel(api);
		vm.seleccionarCancha(2L);
		assertEquals(2L, vm.getEstado().canchaSeleccionada());

		List<CanchaGrilla> canchasDia2 =
				List.of(DatosDePruebaGrilla.cancha(1L, "Cancha 1", 1), DatosDePruebaGrilla.cancha(3L, "Cancha 3", 1));
		api.responder("2026-08-28",
				DatosDePruebaGrilla.grilla(LocalDate.of(2026, 8, 28), RANGO, canchasDia2, List.of()));
		vm.seleccionarFecha("2026-08-28");

		assertNull(vm.getEstado().canchaSeleccionada());
		assertNull(vm.getEstado().error());
	}

	@Test
	void soloLibreEsAccionable() {
		FakeGrillaApi api = new FakeGrillaApi();
		List<TurnoGrilla> turnos = List.of(
				DatosDePruebaGrilla.turno(
						1L, 1L, LocalDateTime.of(2026, 8, 27, 10, 0), EstadoTurnoPublico.LIBRE, 1000, false),
				DatosDePruebaGrilla.turno(
						2L, 1L, LocalDateTime.of(2026, 8, 27, 11, 30), EstadoTurnoPublico.OCUPADO, 1000, false),
				DatosDePruebaGrilla.turno(
						3L, 1L, LocalDateTime.of(2026, 8, 27, 13, 0), EstadoTurnoPublico.BLOQUEADO, 1000, false),
				DatosDePruebaGrilla.turno(
						4L, 1L, LocalDateTime.of(2026, 8, 27, 6, 0), EstadoTurnoPublico.PASADO, 1000, false));
		api.responder(null,
				DatosDePruebaGrilla.grilla(RANGO.minima(), RANGO, List.of(DatosDePruebaGrilla.cancha(1L, "Cancha 1", 1)),
						turnos));
		GrillaViewModel vm = crearViewModel(api);

		vm.elegirTurno(1L);
		vm.elegirTurno(2L);
		vm.elegirTurno(3L);
		vm.elegirTurno(4L);

		assertEquals(1, elegidos.size());
		assertEquals(1L, elegidos.get(0).id());
	}

	@Test
	void esMiaGanaEnElRotuloPeroNoEnLaAccion() {
		TurnoGrilla miTurnoOcupado = DatosDePruebaGrilla.turno(
				5L, 1L, LocalDateTime.of(2026, 8, 27, 18, 30), EstadoTurnoPublico.OCUPADO, 1000, true);

		assertEquals("Tu reserva", FormateoGrilla.etiquetaEstado(miTurnoOcupado.estado(), miTurnoOcupado.esMia()));

		FakeGrillaApi api = new FakeGrillaApi();
		api.responder(null,
				DatosDePruebaGrilla.grilla(RANGO.minima(), RANGO, List.of(DatosDePruebaGrilla.cancha(1L, "Cancha 1", 0)),
						List.of(miTurnoOcupado)));
		GrillaViewModel vm = crearViewModel(api);

		assertFalse(vm.puedeElegir(miTurnoOcupado));
		vm.elegirTurno(5L);
		assertTrue(elegidos.isEmpty());
	}

	@Test
	void errorSeClasificaNoSeGeneraliza() {
		FakeGrillaApi api = new FakeGrillaApi();
		api.responder(null, DatosDePruebaGrilla.grilla(RANGO.minima(), RANGO, List.of(), List.of()));
		GrillaViewModel vm = crearViewModel(api);

		api.fallar("2026-09-20", new GrillaApiException(GrillaApiException.Tipo.FUERA_DE_RANGO, "fuera de rango"));
		vm.seleccionarFecha("2026-09-20");
		assertEquals(GrillaApiException.Tipo.FUERA_DE_RANGO, vm.getEstado().error().tipo());

		api.fallar("2026-08-28", new GrillaApiException(GrillaApiException.Tipo.RED, "sin conexión"));
		vm.seleccionarFecha("2026-08-28");
		assertEquals(GrillaApiException.Tipo.RED, vm.getEstado().error().tipo());

		FakeGrillaApi apiInexistente = new FakeGrillaApi();
		apiInexistente.fallar(null, new GrillaApiException(GrillaApiException.Tipo.INEXISTENTE, "no existe"));
		GrillaViewModel vmInexistente = crearViewModel(apiInexistente);
		assertEquals(GrillaApiException.Tipo.INEXISTENTE, vmInexistente.getEstado().error().tipo());
	}
}
