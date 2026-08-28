package ar.com.padel.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ar.com.padel.TestcontainersConfiguration;
import ar.com.padel.apoyo.DatosDePrueba;
import ar.com.padel.dominio.Cancha;
import ar.com.padel.dominio.Complejo;
import ar.com.padel.dominio.EstadoTurno;
import ar.com.padel.dominio.PrecioFranja;
import ar.com.padel.dominio.Turno;
import ar.com.padel.repositorio.CanchaRepository;
import ar.com.padel.repositorio.ComplejoRepository;
import ar.com.padel.repositorio.PrecioFranjaRepository;
import ar.com.padel.repositorio.TurnoRepository;
import ar.com.padel.servicio.excepcion.FranjaPrecioInexistenteException;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cubre los criterios de aceptación 1-6 del arquitecto para el generador de turnos, contra
 * MySQL real (nunca H2: las columnas generadas y los constraints son justo lo que se prueba).
 * Todos los tests son @Transactional: cada uno arma sus propios datos y Spring hace rollback al final.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@Transactional
class GeneradorTurnosServiceTest {

	@Autowired
	private GeneradorTurnosService generador;
	@Autowired
	private ComplejoRepository complejoRepository;
	@Autowired
	private CanchaRepository canchaRepository;
	@Autowired
	private PrecioFranjaRepository precioFranjaRepository;
	@Autowired
	private TurnoRepository turnoRepository;

	@Test
	void complejo60min_08a22_30dias_generaExactos420Turnos() {
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(LocalTime.of(8, 0), LocalTime.of(22, 0), 60));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		cubrirTodaLaSemana(cancha, LocalTime.of(8, 0), LocalTime.of(22, 0), BigDecimal.TEN);

		ResultadoGeneracion resultado = generador.generar(cancha.getId(), LocalDate.now(), 30);

		assertThat(resultado.creados()).isEqualTo(420); // 14 turnos/día * 30 días
		List<Turno> turnos = turnoRepository.findByCanchaIdOrderByInicioAsc(cancha.getId());
		assertThat(turnos).hasSize(420);
		assertThat(turnos).allMatch(t -> t.getEstado() == EstadoTurno.LIBRE);
		assertThat(turnos).allMatch(t -> t.getFin().equals(t.getInicio().plusMinutes(60)));
		assertThat(turnos).allMatch(t -> !t.getFin().toLocalTime().isAfter(LocalTime.of(22, 0)));
	}

	@Test
	void complejo90min_09a13_1dia_generaExactosDosTurnos() {
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(LocalTime.of(9, 0), LocalTime.of(13, 0), 90));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		cubrirTodaLaSemana(cancha, LocalTime.of(9, 0), LocalTime.of(13, 0), BigDecimal.TEN);
		LocalDate hoy = LocalDate.now();

		ResultadoGeneracion resultado = generador.generar(cancha.getId(), hoy, 1);

		assertThat(resultado.creados()).isEqualTo(2);
		List<Turno> turnos = turnoRepository.findByCanchaIdOrderByInicioAsc(cancha.getId());
		assertThat(turnos).extracting(t -> t.getInicio().toLocalTime())
				.containsExactly(LocalTime.of(9, 0), LocalTime.of(10, 30));
		assertThat(turnoRepository.findByCanchaIdAndInicio(cancha.getId(), hoy.atTime(12, 0))).isEmpty();
	}

	@Test
	void correrDosVeces_esIdempotente() {
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(LocalTime.of(8, 0), LocalTime.of(22, 0), 60));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		cubrirTodaLaSemana(cancha, LocalTime.of(8, 0), LocalTime.of(22, 0), BigDecimal.TEN);
		LocalDate hoy = LocalDate.now();

		ResultadoGeneracion primera = generador.generar(cancha.getId(), hoy, 5);
		ResultadoGeneracion segunda = generador.generar(cancha.getId(), hoy, 5);

		assertThat(primera.creados()).isGreaterThan(0);
		assertThat(segunda.creados()).isZero();
		assertThat(turnoRepository.countByCanchaId(cancha.getId())).isEqualTo(primera.creados());
	}

	@Test
	void noPisaUnTurnoYaReservado() {
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(LocalTime.of(8, 0), LocalTime.of(22, 0), 60));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		cubrirTodaLaSemana(cancha, LocalTime.of(8, 0), LocalTime.of(22, 0), BigDecimal.TEN);
		LocalDate hoy = LocalDate.now();
		generador.generar(cancha.getId(), hoy, 5);

		Turno primerTurno = turnoRepository.findByCanchaIdOrderByInicioAsc(cancha.getId()).get(0);
		primerTurno.setEstado(EstadoTurno.RESERVADO);
		turnoRepository.saveAndFlush(primerTurno);

		ResultadoGeneracion segunda = generador.generar(cancha.getId(), hoy, 5);

		assertThat(segunda.creados()).isZero();
		Turno turnoRecargado = turnoRepository.findById(primerTurno.getId()).orElseThrow();
		assertThat(turnoRecargado.getEstado()).isEqualTo(EstadoTurno.RESERVADO);
	}

	@Test
	void calculaPrecioSegunDiaYFranja() {
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(LocalTime.of(8, 0), LocalTime.of(22, 0), 60));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		// Valle 08-17, pico 17-22, fin de semana 08-22 parejo.
		for (DayOfWeek dia : List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)) {
			precioFranjaRepository.save(new PrecioFranja(cancha, dia, LocalTime.of(8, 0), LocalTime.of(17, 0), new BigDecimal("8000.00")));
			precioFranjaRepository.save(new PrecioFranja(cancha, dia, LocalTime.of(17, 0), LocalTime.of(22, 0), new BigDecimal("12000.00")));
		}
		for (DayOfWeek dia : List.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)) {
			precioFranjaRepository.save(new PrecioFranja(cancha, dia, LocalTime.of(8, 0), LocalTime.of(22, 0), new BigDecimal("14000.00")));
		}

		LocalDate lunes = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
		generador.generar(cancha.getId(), lunes, 7);

		Turno martesPico = turnoRepository.findByCanchaIdAndInicio(cancha.getId(), lunes.plusDays(1).atTime(18, 0)).orElseThrow();
		Turno martesValle = turnoRepository.findByCanchaIdAndInicio(cancha.getId(), lunes.plusDays(1).atTime(10, 0)).orElseThrow();
		Turno sabado = turnoRepository.findByCanchaIdAndInicio(cancha.getId(), lunes.plusDays(5).atTime(10, 0)).orElseThrow();

		assertThat(martesPico.getPrecio()).isEqualByComparingTo("12000.00");
		assertThat(martesValle.getPrecio()).isEqualByComparingTo("8000.00");
		assertThat(sabado.getPrecio()).isEqualByComparingTo("14000.00");
	}

	@Test
	void canchaInactiva_generaCero() {
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(LocalTime.of(8, 0), LocalTime.of(22, 0), 60));
		Cancha cancha = DatosDePrueba.cancha(complejo);
		cancha.setActiva(false);
		cancha = canchaRepository.save(cancha);

		ResultadoGeneracion resultado = generador.generar(cancha.getId(), LocalDate.now(), 30);

		assertThat(resultado).isEqualTo(new ResultadoGeneracion(0, 0));
		assertThat(turnoRepository.countByCanchaId(cancha.getId())).isZero();
	}

	@Test
	void sinFranjaDePrecio_fallaRuidoso() {
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(LocalTime.of(8, 0), LocalTime.of(22, 0), 60));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		// Sin precio_franja: la opción (b) del arquitecto dice que debe fallar, no asumir un precio.

		assertThatThrownBy(() -> generador.generar(cancha.getId(), LocalDate.now(), 1))
				.isInstanceOf(FranjaPrecioInexistenteException.class);
	}

	// ===================== Paso 1: cierre nocturno (ver docs/seed/datos-complejos-mdq.md) =====================

	@Test
	void cierreNocturno_generaElTurnoQueCruzaMedianoche() {
		Complejo complejo = complejoRepository.save(
				DatosDePrueba.complejoConCierreNocturno(LocalTime.of(22, 0), LocalTime.of(1, 0), 60));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		cubrirTodoElDia(cancha, new BigDecimal("1000.00"));
		LocalDate hoy = LocalDate.now();

		ResultadoGeneracion resultado = generador.generar(cancha.getId(), hoy, 1);

		// 22:00-23:00, 23:00-00:00 y 00:00-01:00 (del día siguiente): la jornada completa son 3 horas.
		assertThat(resultado.creados()).isEqualTo(3);
		List<Turno> turnos = turnoRepository.findByCanchaIdOrderByInicioAsc(cancha.getId());
		assertThat(turnos).extracting(Turno::getInicio)
				.containsExactly(hoy.atTime(22, 0), hoy.atTime(23, 0), hoy.plusDays(1).atTime(0, 0));
		assertThat(turnos.get(2).getFin()).isEqualTo(hoy.plusDays(1).atTime(1, 0));
	}

	@Test
	void cierreNocturno_correrDosVeces_esIdempotenteConElTurnoQueCruzaMedianoche() {
		// Regresión puntual: el turno de 00:00 del día siguiente tiene que detectarse como
		// "ya existente" en la segunda corrida (por eso el generador amplía un día el rango
		// de búsqueda); si no, esto rompe con una violación de uk_turno_cancha_inicio.
		Complejo complejo = complejoRepository.save(
				DatosDePrueba.complejoConCierreNocturno(LocalTime.of(22, 0), LocalTime.of(1, 0), 60));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		cubrirTodoElDia(cancha, new BigDecimal("1000.00"));
		LocalDate hoy = LocalDate.now();

		ResultadoGeneracion primera = generador.generar(cancha.getId(), hoy, 1);
		ResultadoGeneracion segunda = generador.generar(cancha.getId(), hoy, 1);

		assertThat(primera.creados()).isEqualTo(3);
		assertThat(segunda.creados()).isZero();
		assertThat(turnoRepository.countByCanchaId(cancha.getId())).isEqualTo(3);
	}

	@Test
	void complejo24Horas_generaExactamenteLosTurnosDeUnDiaCompleto() {
		// Kongo: abre 00:00, "cierra" 24:00 (medianoche del día siguiente).
		Complejo complejo = complejoRepository.save(
				DatosDePrueba.complejoConCierreNocturno(LocalTime.of(0, 0), LocalTime.of(0, 0), 90));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		cubrirTodoElDia(cancha, new BigDecimal("1000.00"));

		ResultadoGeneracion resultado = generador.generar(cancha.getId(), LocalDate.now(), 1);

		assertThat(resultado.creados()).isEqualTo(16); // 24h * 60 / 90 = 16 turnos exactos, sin resto
	}

	@Test
	void precioConHoraHastaFinDeDia_cubreHastaMedianoche() {
		Complejo complejo = complejoRepository.save(DatosDePrueba.complejo(LocalTime.of(18, 0), LocalTime.of(23, 0), 60));
		Cancha cancha = canchaRepository.save(DatosDePrueba.cancha(complejo));
		for (DayOfWeek dia : DayOfWeek.values()) {
			precioFranjaRepository.save(new PrecioFranja(cancha, dia, LocalTime.of(18, 0), LocalTime.MIDNIGHT, new BigDecimal("5000.00")));
		}
		LocalDate hoy = LocalDate.now();

		generador.generar(cancha.getId(), hoy, 1);

		Turno ultimoTurno = turnoRepository.findByCanchaIdAndInicio(cancha.getId(), hoy.atTime(22, 0)).orElseThrow();
		assertThat(ultimoTurno.getPrecio()).isEqualByComparingTo("5000.00");
	}

	private void cubrirTodaLaSemana(Cancha cancha, LocalTime desde, LocalTime hasta, BigDecimal precio) {
		for (DayOfWeek dia : DayOfWeek.values()) {
			precioFranjaRepository.save(new PrecioFranja(cancha, dia, desde, hasta, precio));
		}
	}

	/** Una franja por día, de 00:00 a "fin del día": cubre cualquier hora sin importar cuántas veces cruce medianoche. */
	private void cubrirTodoElDia(Cancha cancha, BigDecimal precio) {
		for (DayOfWeek dia : DayOfWeek.values()) {
			precioFranjaRepository.save(new PrecioFranja(cancha, dia, LocalTime.MIDNIGHT, LocalTime.MIDNIGHT, precio));
		}
	}
}
