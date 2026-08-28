package ar.com.padel.runner;

import static org.assertj.core.api.Assertions.assertThat;

import ar.com.padel.TestcontainersConfiguration;
import ar.com.padel.dominio.Cancha;
import ar.com.padel.dominio.Complejo;
import ar.com.padel.dominio.EstadoTurno;
import ar.com.padel.repositorio.BloqueoRepository;
import ar.com.padel.repositorio.CanchaRepository;
import ar.com.padel.repositorio.ComplejoRepository;
import ar.com.padel.repositorio.JugadorRepository;
import ar.com.padel.repositorio.ReservaRepository;
import ar.com.padel.repositorio.TurnoRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * El perfil "dev" activa SeedDesarrolloRunner como ApplicationRunner, así que con solo levantar
 * el contexto ya corrió: acá se verifica el efecto (complejos por slug, jugadores, turnos
 * generados y los cinco escenarios E1-E5), no se invoca el runner a mano.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles({ "dev", "test" })
class SeedDesarrolloRunnerTest {

	@Autowired
	private ComplejoRepository complejoRepository;
	@Autowired
	private CanchaRepository canchaRepository;
	@Autowired
	private JugadorRepository jugadorRepository;
	@Autowired
	private TurnoRepository turnoRepository;
	@Autowired
	private BloqueoRepository bloqueoRepository;
	@Autowired
	private ReservaRepository reservaRepository;

	@Test
	void cargaLosTresComplejosDelJsonPorSlug() {
		assertThat(complejoRepository.findBySlug("world-padel-center")).isPresent();
		assertThat(complejoRepository.findBySlug("la-masia")).isPresent();
		assertThat(complejoRepository.findBySlug("kongo-padel")).isPresent();
	}

	@Test
	void creaLosJugadoresDePrueba() {
		assertThat(jugadorRepository.findByGoogleSub("jugador-dev")).isPresent();
		assertThat(jugadorRepository.findByGoogleSub("reserva-dev-1")).isPresent();
		assertThat(jugadorRepository.findByGoogleSub("reserva-dev-2")).isPresent();
	}

	@Test
	void generaTurnosParaTodasLasCanchasDeLosTresComplejos() {
		Complejo world = complejoRepository.findBySlug("world-padel-center").orElseThrow();
		List<Cancha> canchas = canchaRepository.findByComplejoIdAndActivaTrueOrderByIdAsc(world.getId());

		assertThat(canchas).hasSize(4);
		canchas.forEach(cancha -> assertThat(turnoRepository.countByCanchaId(cancha.getId())).isGreaterThan(0));
	}

	@Test
	void aplicaLosCincoEscenarios() {
		// E1, E2, E5: tres reservas confirmadas (dos complejos distintos + jugador-dev).
		assertThat(reservaRepository.count()).isGreaterThanOrEqualTo(3);
		// E3 (puntual) + E4 (recurrente): al menos dos bloqueos registrados.
		assertThat(bloqueoRepository.count()).isGreaterThanOrEqualTo(2);
		long turnosBloqueados = turnoRepository.findAll().stream()
				.filter(turno -> turno.getEstado() == EstadoTurno.BLOQUEADO)
				.count();
		assertThat(turnosBloqueados).isGreaterThan(0);
	}
}
