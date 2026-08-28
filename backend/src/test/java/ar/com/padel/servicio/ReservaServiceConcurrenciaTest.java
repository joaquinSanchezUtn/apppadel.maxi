package ar.com.padel.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import ar.com.padel.TestcontainersConfiguration;
import ar.com.padel.apoyo.DatosDePrueba;
import ar.com.padel.dominio.Cancha;
import ar.com.padel.dominio.Complejo;
import ar.com.padel.dominio.EstadoTurno;
import ar.com.padel.dominio.Jugador;
import ar.com.padel.dominio.Turno;
import ar.com.padel.repositorio.CanchaRepository;
import ar.com.padel.repositorio.ComplejoRepository;
import ar.com.padel.repositorio.JugadorRepository;
import ar.com.padel.repositorio.ReservaRepository;
import ar.com.padel.repositorio.TurnoRepository;
import ar.com.padel.servicio.excepcion.TurnoNoDisponibleException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * El test que define el Paso 0 (criterio de aceptación 7 del arquitecto): 100 hilos intentan
 * reservar el mismo turno. Exactamente 1 tiene que ganar. Deliberadamente NO es @Transactional:
 * necesita commits reales para que el row lock de InnoDB serialice a los hilos de verdad.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class ReservaServiceConcurrenciaTest {

	private static final int HILOS = 100;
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

	private Long turnoId;
	private Long complejoId;
	private Long canchaId;
	private List<Long> jugadorIds;

	@Test
	void cienHilos_reservanElMismoTurno_soloUnoGana() throws InterruptedException {
		Complejo complejo = complejoRepository.save(
				DatosDePrueba.complejo(java.time.LocalTime.of(8, 0), java.time.LocalTime.of(22, 0), 60));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		LocalDateTime inicio = LocalDateTime.now(ZONA).plusDays(1).withMinute(0).withSecond(0).withNano(0);
		Turno turno = turnoRepository.save(new Turno(cancha, complejo,
				inicio, inicio.plusMinutes(60),
				EstadoTurno.LIBRE, new BigDecimal("1000.00")));
		List<Jugador> jugadores = new ArrayList<>();
		for (int i = 0; i < HILOS; i++) {
			jugadores.add(DatosDePrueba.jugador());
		}
		jugadorRepository.saveAll(jugadores);

		complejoId = complejo.getId();
		canchaId = cancha.getId();
		turnoId = turno.getId();
		jugadorIds = jugadores.stream().map(Jugador::getId).toList();

		ExecutorService pool = Executors.newFixedThreadPool(HILOS);
		CountDownLatch listos = new CountDownLatch(HILOS);
		CountDownLatch largada = new CountDownLatch(1);
		CountDownLatch terminados = new CountDownLatch(HILOS);
		AtomicInteger exitos = new AtomicInteger();
		AtomicInteger conflictos = new AtomicInteger();
		List<Throwable> inesperadas = Collections.synchronizedList(new ArrayList<>());

		for (Long jugadorId : jugadorIds) {
			pool.submit(() -> {
				try {
					listos.countDown();
					largada.await();
					reservaService.crear(turnoId, jugadorId);
					exitos.incrementAndGet();
				} catch (TurnoNoDisponibleException conflicto) {
					conflictos.incrementAndGet();
				} catch (Throwable inesperada) {
					inesperadas.add(inesperada);
				} finally {
					terminados.countDown();
				}
			});
		}

		listos.await(10, TimeUnit.SECONDS);
		largada.countDown(); // largamos a los 100 hilos lo más juntos posible
		boolean terminaronATiempo = terminados.await(60, TimeUnit.SECONDS);
		pool.shutdown();

		assertThat(terminaronATiempo).as("los 100 hilos deberían terminar dentro del timeout").isTrue();
		assertThat(inesperadas).as("ninguna excepción inesperada (deadlock, lock wait timeout, etc)").isEmpty();
		assertThat(exitos.get()).isEqualTo(1);
		assertThat(conflictos.get()).isEqualTo(HILOS - 1);

		Turno turnoFinal = turnoRepository.findById(turnoId).orElseThrow();
		assertThat(turnoFinal.getEstado()).isEqualTo(EstadoTurno.RESERVADO);
		assertThat(turnoFinal.getVersion()).isGreaterThanOrEqualTo(1L);
		assertThat(reservaRepository.countByTurnoId(turnoId)).isEqualTo(1L);
	}

	@AfterEach
	void limpiar() {
		// No es @Transactional (necesita commits reales), así que limpiamos a mano.
		if (turnoId != null) {
			reservaRepository.deleteAll(reservaRepository.findAll().stream()
					.filter(r -> r.getTurno().getId().equals(turnoId)).toList());
			turnoRepository.deleteById(turnoId);
		}
		if (jugadorIds != null) {
			jugadorRepository.deleteAllById(jugadorIds);
		}
		if (canchaId != null) {
			canchaRepository.deleteById(canchaId);
		}
		if (complejoId != null) {
			complejoRepository.deleteById(complejoId);
		}
	}
}
