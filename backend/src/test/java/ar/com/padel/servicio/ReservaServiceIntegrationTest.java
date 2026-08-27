package ar.com.padel.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ar.com.padel.TestcontainersConfiguration;
import ar.com.padel.apoyo.DatosDePrueba;
import ar.com.padel.dominio.Cancha;
import ar.com.padel.dominio.Complejo;
import ar.com.padel.dominio.EstadoReserva;
import ar.com.padel.dominio.EstadoTurno;
import ar.com.padel.dominio.Jugador;
import ar.com.padel.dominio.Reserva;
import ar.com.padel.dominio.Turno;
import ar.com.padel.repositorio.CanchaRepository;
import ar.com.padel.repositorio.ComplejoRepository;
import ar.com.padel.repositorio.JugadorRepository;
import ar.com.padel.repositorio.ReservaRepository;
import ar.com.padel.repositorio.TurnoRepository;
import ar.com.padel.servicio.excepcion.ReservaInvalidaException;
import ar.com.padel.servicio.excepcion.TurnoBloqueadoException;
import ar.com.padel.servicio.excepcion.TurnoNoDisponibleException;
import ar.com.padel.servicio.excepcion.TurnoNoEncontradoException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cubre los criterios de aceptación 9, 10 y 11 del arquitecto (defensa de la base, cancelar y
 * re-reservar, ventana temporal) más las validaciones de negocio del flujo de creación.
 * @Transactional: cada test arma sus datos y Spring hace rollback al final.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@Transactional
class ReservaServiceIntegrationTest {

	// Misma zona que padel.zona en application(-test).yml: ReservaService compara "ahora" en esa
	// zona, así que las fechas de prueba tienen que construirse igual (independiente del TZ de la JVM).
	private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");

	@Autowired
	private ReservaService reservaService;
	@Autowired
	private ComplejoRepository complejoRepository;
	@Autowired
	private CanchaRepository canchaRepository;
	@Autowired
	private JugadorRepository jugadorRepository;
	@Autowired
	private TurnoRepository turnoRepository;
	@Autowired
	private ReservaRepository reservaRepository;
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void reservarTurnoInexistente_lanzaTurnoNoEncontrado() {
		Jugador jugador = jugadorRepository.save(DatosDePrueba.jugador());

		assertThatThrownBy(() -> reservaService.crear(999_999L, jugador.getId()))
				.isInstanceOf(TurnoNoEncontradoException.class);
	}

	@Test
	void reservarConMenosDeAnticipacionMinima_lanzaReservaInvalida() {
		Turno turno = crearTurno(EstadoTurno.LIBRE, LocalDateTime.now(ZONA).plusMinutes(5), true);
		Jugador jugador = jugadorRepository.save(DatosDePrueba.jugador());

		assertThatThrownBy(() -> reservaService.crear(turno.getId(), jugador.getId()))
				.isInstanceOf(ReservaInvalidaException.class);
	}

	@Test
	void reservarMasAlaDeLosDiasMaximos_lanzaReservaInvalida() {
		Turno turno = crearTurno(EstadoTurno.LIBRE, LocalDateTime.now(ZONA).plusDays(20), true);
		Jugador jugador = jugadorRepository.save(DatosDePrueba.jugador());

		assertThatThrownBy(() -> reservaService.crear(turno.getId(), jugador.getId()))
				.isInstanceOf(ReservaInvalidaException.class);
	}

	@Test
	void reservarConCanchaInactiva_lanzaReservaInvalida() {
		Turno turno = crearTurno(EstadoTurno.LIBRE, LocalDateTime.now(ZONA).plusDays(1), false);
		Jugador jugador = jugadorRepository.save(DatosDePrueba.jugador());

		assertThatThrownBy(() -> reservaService.crear(turno.getId(), jugador.getId()))
				.isInstanceOf(ReservaInvalidaException.class);
	}

	@Test
	void reservarTurnoBloqueado_lanzaTurnoBloqueado() {
		Turno turno = crearTurno(EstadoTurno.BLOQUEADO, LocalDateTime.now(ZONA).plusDays(1), true);
		Jugador jugador = jugadorRepository.save(DatosDePrueba.jugador());

		assertThatThrownBy(() -> reservaService.crear(turno.getId(), jugador.getId()))
				.isInstanceOf(TurnoBloqueadoException.class);
	}

	@Test
	void reservarDosVecesSecuencial_segundaLanzaTurnoNoDisponible() {
		Turno turno = crearTurno(EstadoTurno.LIBRE, LocalDateTime.now(ZONA).plusDays(1), true);
		Jugador jugador1 = jugadorRepository.save(DatosDePrueba.jugador());
		Jugador jugador2 = jugadorRepository.save(DatosDePrueba.jugador());

		reservaService.crear(turno.getId(), jugador1.getId());

		assertThatThrownBy(() -> reservaService.crear(turno.getId(), jugador2.getId()))
				.isInstanceOf(TurnoNoDisponibleException.class);
		assertThat(reservaRepository.countByTurnoId(turno.getId())).isEqualTo(1L);
	}

	@Test
	void insertarDosReservasConfirmadasPorSql_violaConstraintUnico() {
		Turno turno = crearTurno(EstadoTurno.LIBRE, LocalDateTime.now(ZONA).plusDays(1), true);
		Jugador jugador1 = jugadorRepository.save(DatosDePrueba.jugador());
		Jugador jugador2 = jugadorRepository.save(DatosDePrueba.jugador());

		insertarReservaConfirmadaPorSql(turno.getId(), jugador1.getId());

		assertThatThrownBy(() -> insertarReservaConfirmadaPorSql(turno.getId(), jugador2.getId()))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void cancelarYReReservar_permiteUnaNuevaReserva() {
		Turno turno = crearTurno(EstadoTurno.LIBRE, LocalDateTime.now(ZONA).plusDays(1), true);
		Jugador jugador1 = jugadorRepository.save(DatosDePrueba.jugador());
		Jugador jugador2 = jugadorRepository.save(DatosDePrueba.jugador());

		Reserva primeraReserva = reservaService.crear(turno.getId(), jugador1.getId());
		reservaService.cancelar(primeraReserva.getId());

		Reserva primeraRecargada = reservaRepository.findById(primeraReserva.getId()).orElseThrow();
		assertThat(primeraRecargada.getEstado()).isEqualTo(EstadoReserva.CANCELADA);
		assertThat(primeraRecargada.getActiva()).isNull();

		Turno turnoRecargado = turnoRepository.findById(turno.getId()).orElseThrow();
		assertThat(turnoRecargado.getEstado()).isEqualTo(EstadoTurno.LIBRE);

		Reserva segundaReserva = reservaService.crear(turno.getId(), jugador2.getId());

		assertThat(reservaRepository.countByTurnoId(turno.getId())).isEqualTo(2L);
		assertThat(reservaRepository.countByTurnoIdAndEstado(turno.getId(), EstadoReserva.CONFIRMADA)).isEqualTo(1L);
		assertThat(segundaReserva.getActiva()).isTrue();
	}

	private Turno crearTurno(EstadoTurno estado, LocalDateTime inicio, boolean canchaActiva) {
		Complejo complejo = complejoRepository.save(
				DatosDePrueba.complejo(java.time.LocalTime.of(8, 0), java.time.LocalTime.of(22, 0), 60));
		Cancha cancha = DatosDePrueba.cancha(complejo);
		cancha.setActiva(canchaActiva);
		cancha = canchaRepository.save(cancha);
		return turnoRepository.save(new Turno(cancha, complejo, inicio, inicio.plusMinutes(60), estado, new BigDecimal("1000.00")));
	}

	private void insertarReservaConfirmadaPorSql(Long turnoId, Long jugadorId) {
		jdbcTemplate.update(
				"insert into reserva (turno_id, jugador_id, estado, precio, creada_en) values (?, ?, 'CONFIRMADA', 1000.00, now(6))",
				turnoId, jugadorId);
	}
}
