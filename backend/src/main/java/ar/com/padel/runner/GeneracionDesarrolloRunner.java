package ar.com.padel.runner;

import ar.com.padel.config.PadelProperties;
import ar.com.padel.dominio.Cancha;
import ar.com.padel.repositorio.CanchaRepository;
import ar.com.padel.servicio.GeneradorTurnosService;
import ar.com.padel.servicio.ResultadoGeneracion;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Solo en dev: corre después del seed (R__seed_dev.sql) y genera los próximos N días de turnos
 * para todas las canchas activas, usando el mismo servicio que va a usar producción.
 * En producción esto será un cron diario (fuera de alcance del Paso 0).
 */
@Component
@Profile("dev")
public class GeneracionDesarrolloRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(GeneracionDesarrolloRunner.class);

	private final CanchaRepository canchaRepository;
	private final GeneradorTurnosService generadorTurnosService;
	private final PadelProperties propiedades;

	public GeneracionDesarrolloRunner(CanchaRepository canchaRepository, GeneradorTurnosService generadorTurnosService,
			PadelProperties propiedades) {
		this.canchaRepository = canchaRepository;
		this.generadorTurnosService = generadorTurnosService;
		this.propiedades = propiedades;
	}

	@Override
	public void run(ApplicationArguments args) {
		LocalDate desde = LocalDate.now(ZoneId.of(propiedades.zona()));
		int dias = propiedades.generacion().dias();
		List<Cancha> canchasActivas = canchaRepository.findAllByActivaTrueAndComplejo_ActivoTrue();

		for (Cancha cancha : canchasActivas) {
			ResultadoGeneracion resultado = generadorTurnosService.generar(cancha.getId(), desde, dias);
			log.info("Generación dev: cancha {} -> {} turnos creados, {} salteados",
					cancha.getId(), resultado.creados(), resultado.salteados());
		}
	}
}
