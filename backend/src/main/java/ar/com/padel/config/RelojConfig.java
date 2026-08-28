package ar.com.padel.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Reloj del sistema fijado a la zona del dominio (padel.zona). Se inyecta en vez de llamar
 * a {@code LocalDateTime.now()} directo: así los tests pueden reemplazarlo por un reloj fijo
 * y no depender de la hora real de la máquina que corre el test.
 */
@Configuration
public class RelojConfig {

	@Bean
	Clock reloj(PadelProperties propiedades) {
		return Clock.system(ZoneId.of(propiedades.zona()));
	}
}
