package ar.com.padel.runner;

import ar.com.padel.config.PadelProperties;
import ar.com.padel.dominio.Bloqueo;
import ar.com.padel.dominio.Cancha;
import ar.com.padel.dominio.Complejo;
import ar.com.padel.dominio.EstadoTurno;
import ar.com.padel.dominio.Jugador;
import ar.com.padel.dominio.PrecioFranja;
import ar.com.padel.dominio.TipoBloqueo;
import ar.com.padel.dominio.Turno;
import ar.com.padel.repositorio.BloqueoRepository;
import ar.com.padel.repositorio.CanchaRepository;
import ar.com.padel.repositorio.ComplejoRepository;
import ar.com.padel.repositorio.JugadorRepository;
import ar.com.padel.repositorio.PrecioFranjaRepository;
import ar.com.padel.repositorio.TurnoRepository;
import ar.com.padel.seguridad.SesionDesarrollo;
import ar.com.padel.servicio.GeneradorTurnosService;
import ar.com.padel.servicio.ReservaService;
import ar.com.padel.servicio.ResultadoGeneracion;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Solo en perfil "dev": carga los complejos de {@code seed/complejos-dev.json} (idempotente por
 * slug, nunca por migración Flyway: ver docs/seed/datos-complejos-mdq.md), genera los turnos
 * de los próximos N días y arma cinco escenarios (E1-E5) para ver en la grilla todos los estados
 * posibles: reservas confirmadas, un bloqueo puntual, un bloqueo recurrente y turnos pasados
 * (estos últimos surgen solos: no hace falta sembrarlos, cualquier turno de hoy anterior a la
 * hora actual ya se ve PASADO).
 */
@Component
@Profile("dev")
public class SeedDesarrolloRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(SeedDesarrolloRunner.class);

	private static final String RECURSO_SEED = "seed/complejos-dev.json";
	private static final String GOOGLE_SUB_RESERVA_1 = "reserva-dev-1";
	private static final String GOOGLE_SUB_RESERVA_2 = "reserva-dev-2";

	private final ComplejoRepository complejoRepository;
	private final CanchaRepository canchaRepository;
	private final PrecioFranjaRepository precioFranjaRepository;
	private final JugadorRepository jugadorRepository;
	private final TurnoRepository turnoRepository;
	private final BloqueoRepository bloqueoRepository;
	private final GeneradorTurnosService generadorTurnosService;
	private final ReservaService reservaService;
	private final PadelProperties propiedades;
	private final Clock reloj;
	// Instancia propia, no un bean de Spring: el JSON del seed son todos strings (las horas se
	// parsean a mano), así que no hace falta la configuración de Jackson de la app y evita
	// depender de que JacksonAutoConfiguration exponga un ObjectMapper inyectable.
	// Los campos "fuente"/"verificar" del JSON son informativos (ver docs/seed/datos-complejos-mdq.md):
	// el loader los ignora a propósito.
	private final ObjectMapper objectMapper = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	public SeedDesarrolloRunner(ComplejoRepository complejoRepository, CanchaRepository canchaRepository,
			PrecioFranjaRepository precioFranjaRepository, JugadorRepository jugadorRepository,
			TurnoRepository turnoRepository, BloqueoRepository bloqueoRepository,
			GeneradorTurnosService generadorTurnosService, ReservaService reservaService,
			PadelProperties propiedades, Clock reloj) {
		this.complejoRepository = complejoRepository;
		this.canchaRepository = canchaRepository;
		this.precioFranjaRepository = precioFranjaRepository;
		this.jugadorRepository = jugadorRepository;
		this.turnoRepository = turnoRepository;
		this.bloqueoRepository = bloqueoRepository;
		this.generadorTurnosService = generadorTurnosService;
		this.reservaService = reservaService;
		this.propiedades = propiedades;
		this.reloj = reloj;
	}

	@Override
	public void run(ApplicationArguments args) throws IOException {
		cargarComplejos(leerSeed());
		crearJugadoresDePrueba();
		generarTurnos();
		aplicarEscenarios();
	}

	// ===================== Carga de complejos =====================

	private SeedRaiz leerSeed() throws IOException {
		try (InputStream entrada = new ClassPathResource(RECURSO_SEED).getInputStream()) {
			return objectMapper.readValue(entrada, SeedRaiz.class);
		}
	}

	@Transactional
	void cargarComplejos(SeedRaiz raiz) {
		for (SeedComplejo datos : raiz.complejos()) {
			if (complejoRepository.findBySlug(datos.slug()).isPresent()) {
				log.info("Seed: complejo '{}' ya existe, salteado", datos.slug());
				continue;
			}
			LocalTime apertura = parseHora(datos.horaApertura());
			LocalTime cierre = parseHora(datos.horaCierre());
			// El cierre cruza medianoche cuando su hora "numérica" no es posterior a la apertura
			// (ej. 08:00 -> 00:30, o 00:00 -> 00:00 para un complejo de 24 hs).
			boolean cierreDiaSiguiente = !cierre.isAfter(apertura);

			Complejo complejo = complejoRepository.save(new Complejo(
					datos.slug(), datos.nombre(), datos.direccion(), datos.zona(), datos.telefono(),
					apertura, cierre, cierreDiaSiguiente, datos.duracionTurnoMin(), datos.diasAnticipacion()));

			for (SeedCancha datosCancha : datos.canchas()) {
				Cancha cancha = canchaRepository.save(new Cancha(complejo, datosCancha.nombre(), datosCancha.techada()));
				for (SeedPrecio datosPrecio : datos.precios()) {
					for (DayOfWeek dia : diasDe(datosPrecio.diasSemana())) {
						precioFranjaRepository.save(new PrecioFranja(cancha, dia,
								parseHora(datosPrecio.horaDesde()), parseHora(datosPrecio.horaHasta()), datosPrecio.precio()));
					}
				}
			}
			log.info("Seed: complejo '{}' cargado con {} canchas", datos.slug(), datos.canchas().size());
		}
	}

	private List<DayOfWeek> diasDe(String diasSemana) {
		if ("todos".equals(diasSemana)) {
			return List.of(DayOfWeek.values());
		}
		throw new IllegalArgumentException("Valor de diasSemana no soportado en el seed: " + diasSemana);
	}

	// "24:00" no es un LocalTime válido (el máximo es 23:59:59): se usa como forma legible de
	// escribir "medianoche del día siguiente", que en la base es el valor especial 00:00.
	private static LocalTime parseHora(String valor) {
		return "24:00".equals(valor) ? LocalTime.MIDNIGHT : LocalTime.parse(valor);
	}

	// ===================== Jugadores de prueba =====================

	private void crearJugadoresDePrueba() {
		crearJugadorSiNoExiste(SesionDesarrollo.GOOGLE_SUB_JUGADOR_DEV, "Jugador de prueba", "jugador-dev@dev.local");
		crearJugadorSiNoExiste(GOOGLE_SUB_RESERVA_1, "Reserva de prueba 1", "reserva-dev-1@dev.local");
		crearJugadorSiNoExiste(GOOGLE_SUB_RESERVA_2, "Reserva de prueba 2", "reserva-dev-2@dev.local");
	}

	private void crearJugadorSiNoExiste(String googleSub, String nombre, String email) {
		if (jugadorRepository.findByGoogleSub(googleSub).isEmpty()) {
			jugadorRepository.save(new Jugador(googleSub, nombre, email, null));
		}
	}

	// ===================== Generación de turnos =====================

	private void generarTurnos() {
		LocalDate desde = LocalDate.now(reloj);
		int dias = propiedades.generacion().dias();
		List<Cancha> canchasActivas = canchaRepository.findAllByActivaTrueAndComplejo_ActivoTrue();
		for (Cancha cancha : canchasActivas) {
			ResultadoGeneracion resultado = generadorTurnosService.generar(cancha.getId(), desde, dias);
			log.info("Seed: cancha {} -> {} turnos creados, {} salteados",
					cancha.getId(), resultado.creados(), resultado.salteados());
		}
	}

	// ===================== Escenarios E1-E5 (ver docs/seed/datos-complejos-mdq.md) =====================

	private void aplicarEscenarios() {
		LocalDateTime ahora = LocalDateTime.now(reloj);
		// Las reservas van "de mañana en adelante": ahora mismo puede faltar menos de la
		// anticipación mínima para el próximo turno libre de hoy, y eso haría fallar el seed.
		LocalDateTime umbralReservas = LocalDate.now(reloj).plusDays(1).atStartOfDay().minusNanos(1);

		complejoRepository.findBySlug("world-padel-center").ifPresent(world -> {
			List<Cancha> canchas = canchaRepository.findByComplejoIdAndActivaTrueOrderByIdAsc(world.getId());
			if (!canchas.isEmpty()) {
				// E1: reserva confirmada en World Padel Center.
				reservarSiHayTurno(canchas.get(0).getId(), umbralReservas, GOOGLE_SUB_RESERVA_1, "E1");
			}
			if (canchas.size() >= 3) {
				// E4: bloqueo recurrente, todos los martes 8:00-9:30, en una cancha de World.
				bloquearRecurrenteMartes(world, canchas.get(2), LocalTime.of(8, 0), LocalTime.of(9, 30), "E4");
			}
		});

		complejoRepository.findBySlug("la-masia").ifPresent(laMasia -> {
			List<Cancha> canchas = canchaRepository.findByComplejoIdAndActivaTrueOrderByIdAsc(laMasia.getId());
			if (canchas.size() >= 2) {
				// E2: reserva confirmada en La Masia (distinto complejo que E1).
				reservarSiHayTurno(canchas.get(1).getId(), umbralReservas, GOOGLE_SUB_RESERVA_2, "E2");
			}
			if (!canchas.isEmpty()) {
				// E5: reserva a nombre del jugador de prueba "jugador-dev" (el de SesionDesarrollo).
				reservarSiHayTurno(canchas.get(0).getId(), umbralReservas, SesionDesarrollo.GOOGLE_SUB_JUGADOR_DEV, "E5");
			}
		});

		complejoRepository.findBySlug("kongo-padel").ifPresent(kongo -> {
			List<Cancha> canchas = canchaRepository.findByComplejoIdAndActivaTrueOrderByIdAsc(kongo.getId());
			if (!canchas.isEmpty()) {
				// E3: bloqueo puntual, hoy, un turno.
				bloquearPuntualSiHayTurno(kongo, canchas.get(0), ahora, "E3");
			}
		});
	}

	private void reservarSiHayTurno(Long canchaId, LocalDateTime umbral, String googleSubJugador, String escenario) {
		Optional<Turno> turno = proximoTurnoLibre(canchaId, umbral);
		if (turno.isEmpty()) {
			log.warn("Seed {}: no encontré un turno LIBRE para la cancha {} después de {}", escenario, canchaId, umbral);
			return;
		}
		Optional<Jugador> jugador = jugadorRepository.findByGoogleSub(googleSubJugador);
		if (jugador.isEmpty()) {
			log.warn("Seed {}: no encontré al jugador '{}'", escenario, googleSubJugador);
			return;
		}
		try {
			reservaService.crear(turno.get().getId(), jugador.get().getId());
			log.info("Seed {}: turno {} reservado para '{}'", escenario, turno.get().getId(), googleSubJugador);
		} catch (RuntimeException excepcion) {
			log.warn("Seed {}: no pude reservar el turno {} ({})", escenario, turno.get().getId(), excepcion.getMessage());
		}
	}

	@Transactional
	void bloquearPuntualSiHayTurno(Complejo complejo, Cancha cancha, LocalDateTime umbral, String escenario) {
		Optional<Turno> turnoOpt = proximoTurnoLibre(cancha.getId(), umbral);
		if (turnoOpt.isEmpty()) {
			log.warn("Seed {}: no encontré un turno LIBRE para la cancha {}", escenario, cancha.getId());
			return;
		}
		Turno turno = turnoOpt.get();
		turno.setEstado(EstadoTurno.BLOQUEADO);
		turnoRepository.save(turno);
		if (!bloqueoRepository.existsByCanchaIdAndTipo(cancha.getId(), TipoBloqueo.PUNTUAL)) {
			bloqueoRepository.save(Bloqueo.puntual(complejo, cancha, turno.getInicio(), turno.getFin(),
					"Evento privado (seed dev)"));
		}
		log.info("Seed {}: turno {} bloqueado (puntual)", escenario, turno.getId());
	}

	@Transactional
	void bloquearRecurrenteMartes(Complejo complejo, Cancha cancha, LocalTime horaDesde, LocalTime horaHasta, String escenario) {
		List<Turno> turnosMartes = turnoRepository.findByCanchaIdOrderByInicioAsc(cancha.getId()).stream()
				.filter(t -> t.getInicio().getDayOfWeek() == DayOfWeek.TUESDAY)
				.filter(t -> !t.getInicio().toLocalTime().isBefore(horaDesde) && t.getInicio().toLocalTime().isBefore(horaHasta))
				.filter(t -> t.getEstado() == EstadoTurno.LIBRE)
				.toList();
		turnosMartes.forEach(t -> t.setEstado(EstadoTurno.BLOQUEADO));
		turnoRepository.saveAll(turnosMartes);
		if (!turnosMartes.isEmpty()) {
			log.info("Seed {}: {} turnos de los martes bloqueados en cancha {}", escenario, turnosMartes.size(), cancha.getId());
		}
		if (!bloqueoRepository.existsByCanchaIdAndTipoAndDiaSemana(cancha.getId(), TipoBloqueo.RECURRENTE, DayOfWeek.TUESDAY)) {
			bloqueoRepository.save(Bloqueo.recurrente(complejo, cancha, DayOfWeek.TUESDAY, horaDesde, horaHasta,
					LocalDate.now(reloj), null, "Mantenimiento semanal (seed dev)"));
		}
	}

	private Optional<Turno> proximoTurnoLibre(Long canchaId, LocalDateTime umbral) {
		return turnoRepository.findByCanchaIdOrderByInicioAsc(canchaId).stream()
				.filter(t -> t.getEstado() == EstadoTurno.LIBRE)
				.filter(t -> t.getInicio().isAfter(umbral))
				.findFirst();
	}

	// ===================== Forma del JSON de seed =====================

	private record SeedRaiz(List<SeedComplejo> complejos) {
	}

	private record SeedComplejo(
			String slug,
			String nombre,
			String direccion,
			String zona,
			String telefono,
			String horaApertura,
			String horaCierre,
			int duracionTurnoMin,
			int diasAnticipacion,
			List<SeedCancha> canchas,
			List<SeedPrecio> precios) {
	}

	private record SeedCancha(String nombre, boolean techada) {
	}

	private record SeedPrecio(String diasSemana, String horaDesde, String horaHasta, BigDecimal precio) {
	}
}
