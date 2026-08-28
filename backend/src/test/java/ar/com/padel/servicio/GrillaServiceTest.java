package ar.com.padel.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import ar.com.padel.TestcontainersConfiguration;
import ar.com.padel.apoyo.DatosDePrueba;
import ar.com.padel.dominio.Cancha;
import ar.com.padel.dominio.Complejo;
import ar.com.padel.dominio.EstadoTurno;
import ar.com.padel.dominio.Jugador;
import ar.com.padel.dominio.Reserva;
import ar.com.padel.dominio.Turno;
import ar.com.padel.repositorio.CanchaRepository;
import ar.com.padel.repositorio.ComplejoRepository;
import ar.com.padel.repositorio.JugadorRepository;
import ar.com.padel.repositorio.ReservaRepository;
import ar.com.padel.repositorio.TurnoRepository;
import ar.com.padel.seguridad.SesionActual;
import ar.com.padel.servicio.excepcion.ComplejoNoEncontradoException;
import ar.com.padel.servicio.excepcion.FechaFueraDeRangoException;
import ar.com.padel.web.dto.EstadoTurnoPublico;
import ar.com.padel.web.dto.GrillaCanchaDto;
import ar.com.padel.web.dto.GrillaResponse;
import ar.com.padel.web.dto.GrillaTurnoDto;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cubre la lógica de GrillaService: rango de fechas, mapeo a EstadoTurnoPublico (LIBRE, OCUPADO,
 * BLOQUEADO, PASADO), y que el turno "pertenece" al día en que empieza (cierre nocturno).
 * Contra MySQL real: el filtro de la grilla por "inicio" y el join con cancha son justo lo que se prueba.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@Transactional
class GrillaServiceTest {

	private static final LocalTime APERTURA = LocalTime.of(8, 0);
	private static final LocalTime CIERRE = LocalTime.of(22, 0);

	@Autowired
	private GrillaService grillaService;
	@Autowired
	private ComplejoRepository complejoRepository;
	@Autowired
	private CanchaRepository canchaRepository;
	@Autowired
	private TurnoRepository turnoRepository;
	@Autowired
	private ReservaRepository reservaRepository;
	@Autowired
	private JugadorRepository jugadorRepository;
	@Autowired
	private Clock reloj;

	// SesionAnonima es la implementación real en el perfil "test" (siempre Optional.empty());
	// la reemplazamos acá para poder probar también el caso "hay alguien logueado".
	@MockitoBean
	private SesionActual sesionActual;

	@Test
	void complejoInexistente_lanzaComplejoNoEncontrado() {
		when(sesionActual.jugadorId()).thenReturn(Optional.empty());

		assertThatThrownBy(() -> grillaService.obtenerGrilla("no-existe", LocalDate.now(reloj)))
				.isInstanceOf(ComplejoNoEncontradoException.class);
	}

	@Test
	void fechaAnterior_lanzaFechaFueraDeRango() {
		when(sesionActual.jugadorId()).thenReturn(Optional.empty());
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(APERTURA, CIERRE, 90));

		assertThatThrownBy(() -> grillaService.obtenerGrilla(complejo.getSlug(), LocalDate.now(reloj).minusDays(1)))
				.isInstanceOf(FechaFueraDeRangoException.class);
	}

	@Test
	void fechaMasAlaDeLaAnticipacion_lanzaFechaFueraDeRango() {
		when(sesionActual.jugadorId()).thenReturn(Optional.empty());
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(APERTURA, CIERRE, false, 90, 6));

		assertThatThrownBy(() -> grillaService.obtenerGrilla(complejo.getSlug(), LocalDate.now(reloj).plusDays(7)))
				.isInstanceOf(FechaFueraDeRangoException.class);
	}

	@Test
	void turnoLibre_seVeComoLibre() {
		when(sesionActual.jugadorId()).thenReturn(Optional.empty());
		// La fecha de consulta sale del propio inicio del turno (no de "ahora"): así el test no
		// es sensible a la hora del día en que corre (si "ahora + 30 min" cae en el día siguiente).
		LocalDateTime inicio = LocalDateTime.now(reloj).plusMinutes(30);
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(APERTURA, CIERRE, 90));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		crearTurno(cancha, complejo, inicio, EstadoTurno.LIBRE);

		GrillaResponse grilla = grillaService.obtenerGrilla(complejo.getSlug(), inicio.toLocalDate());

		assertThat(soloTurno(grilla).estado()).isEqualTo(EstadoTurnoPublico.LIBRE);
	}

	@Test
	void turnoReservado_seVeComoOcupado() {
		when(sesionActual.jugadorId()).thenReturn(Optional.empty());
		LocalDateTime inicio = LocalDateTime.now(reloj).plusMinutes(30);
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(APERTURA, CIERRE, 90));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		Turno turno = crearTurno(cancha, complejo, inicio, EstadoTurno.RESERVADO);
		Jugador jugador = jugadorRepository.save(DatosDePrueba.jugador());
		reservaRepository.save(new Reserva(turno, jugador, turno.getPrecio()));

		GrillaResponse grilla = grillaService.obtenerGrilla(complejo.getSlug(), inicio.toLocalDate());

		assertThat(soloTurno(grilla).estado()).isEqualTo(EstadoTurnoPublico.OCUPADO);
		assertThat(soloTurno(grilla).esDeLaSesionActual()).isFalse();
	}

	@Test
	void turnoReservadoPorLaSesionActual_marcaEsDeLaSesionActual() {
		LocalDateTime inicio = LocalDateTime.now(reloj).plusMinutes(30);
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(APERTURA, CIERRE, 90));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		Turno turno = crearTurno(cancha, complejo, inicio, EstadoTurno.RESERVADO);
		Jugador jugador = jugadorRepository.save(DatosDePrueba.jugador());
		reservaRepository.save(new Reserva(turno, jugador, turno.getPrecio()));
		when(sesionActual.jugadorId()).thenReturn(Optional.of(jugador.getId()));

		GrillaResponse grilla = grillaService.obtenerGrilla(complejo.getSlug(), inicio.toLocalDate());

		assertThat(soloTurno(grilla).esDeLaSesionActual()).isTrue();
	}

	@Test
	void turnoBloqueado_seVeComoBloqueado() {
		when(sesionActual.jugadorId()).thenReturn(Optional.empty());
		LocalDateTime inicio = LocalDateTime.now(reloj).plusMinutes(30);
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(APERTURA, CIERRE, 90));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		crearTurno(cancha, complejo, inicio, EstadoTurno.BLOQUEADO);

		GrillaResponse grilla = grillaService.obtenerGrilla(complejo.getSlug(), inicio.toLocalDate());

		assertThat(soloTurno(grilla).estado()).isEqualTo(EstadoTurnoPublico.BLOQUEADO);
	}

	@Test
	void turnoYaEmpezado_seVeComoPasadoSinImportarElEstadoDeBase() {
		when(sesionActual.jugadorId()).thenReturn(Optional.empty());
		LocalDateTime ahora = LocalDateTime.now(reloj);
		// Primer minuto de hoy: siempre anterior a "ahora" y siempre del mismo día que "hoy".
		LocalDateTime inicio = ahora.toLocalDate().atStartOfDay().plusMinutes(1);
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(APERTURA, CIERRE, 90));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		// Turno que ya empezó, aunque en la base siga LIBRE.
		crearTurno(cancha, complejo, inicio, EstadoTurno.LIBRE);

		GrillaResponse grilla = grillaService.obtenerGrilla(complejo.getSlug(), ahora.toLocalDate());

		assertThat(soloTurno(grilla).estado()).isEqualTo(EstadoTurnoPublico.PASADO);
	}

	@Test
	void cierreNocturno_elTurnoApareceEnLaGrillaDelDiaEnQueEmpieza() {
		when(sesionActual.jugadorId()).thenReturn(Optional.empty());
		LocalDateTime ahora = LocalDateTime.now(reloj);
		LocalDate manana = ahora.toLocalDate().plusDays(1);
		Complejo complejo = complejoRepository.save(
				DatosDePrueba.complejoConCierreNocturno(LocalTime.of(22, 0), LocalTime.of(1, 0), 90));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		// Turno que arranca a las 23:00 de "mañana" y termina 00:30 del día siguiente a "mañana".
		Turno turno = crearTurno(cancha, complejo, manana.atTime(23, 0), EstadoTurno.LIBRE);

		GrillaResponse grillaDelDiaQueEmpieza = grillaService.obtenerGrilla(complejo.getSlug(), manana);
		GrillaResponse grillaDelDiaSiguiente = grillaService.obtenerGrilla(complejo.getSlug(), manana.plusDays(1));

		assertThat(soloTurno(grillaDelDiaQueEmpieza).turnoId()).isEqualTo(turno.getId());
		assertThat(grillaDelDiaSiguiente.canchas().get(0).turnos()).isEmpty();
	}

	private Turno crearTurno(Cancha cancha, Complejo complejo, LocalDateTime inicio, EstadoTurno estado) {
		return turnoRepository.save(new Turno(cancha, complejo, inicio, inicio.plusMinutes(90), estado, new BigDecimal("1000.00")));
	}

	private GrillaTurnoDto soloTurno(GrillaResponse grilla) {
		List<GrillaCanchaDto> canchas = grilla.canchas();
		assertThat(canchas).hasSize(1);
		assertThat(canchas.get(0).turnos()).hasSize(1);
		return canchas.get(0).turnos().get(0);
	}
}
